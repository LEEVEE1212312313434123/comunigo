<?php

use Slim\App;
use App\Infrastructure\Http\Controllers\AuthController;
use App\Infrastructure\Http\Controllers\MediaController;
use App\Infrastructure\Http\Middleware\JwtMiddleware;

return function (App $app) {
    // Rutas públicas
    $app->post('/api/auth/login', [AuthController::class, 'login']);
    $app->post('/api/auth/register', [AuthController::class, 'register']);
    $app->post('/api/auth/google', [AuthController::class, 'loginWithGoogle']);

    // Rutas protegidas (Requieren JWT)
    $app->group('/api', function (\Slim\Routing\RouteCollectorProxy $group) {
        // Profile Modules
        $group->get('/profile', \App\Infrastructure\Http\Controllers\ProfileController::class . ':getProfile');
        $group->put('/profile', \App\Infrastructure\Http\Controllers\ProfileController::class . ':updateProfile');
        $group->delete('/profile', \App\Infrastructure\Http\Controllers\ProfileController::class . ':deleteProfile');
        $group->post('/profile/avatar', \App\Infrastructure\Http\Controllers\MediaController::class . ':upload');
        
        $group->post('/chat', \App\Infrastructure\Http\Controllers\ChatController::class . ':sendMessage');
        $group->post('/chat/action', \App\Infrastructure\Http\Controllers\ChatController::class . ':processAction');
        
        $group->get('/friends', \App\Infrastructure\Http\Controllers\FriendController::class . ':listFriends');
        $group->post('/friends', \App\Infrastructure\Http\Controllers\FriendController::class . ':addFriend');
        $group->put('/friends/{id}', \App\Infrastructure\Http\Controllers\FriendController::class . ':updateFriend');
        $group->delete('/friends/{id}', \App\Infrastructure\Http\Controllers\FriendController::class . ':deleteFriend');
        
        $group->post('/sos/trigger', \App\Infrastructure\Http\Controllers\FriendController::class . ':triggerSos');
        
        $group->post('/payments', \App\Infrastructure\Http\Controllers\PaymentController::class . ':process');
        $group->get('/payments/history', \App\Infrastructure\Http\Controllers\PaymentController::class . ':listPayments');
        
        // Routes / Entities
        $group->post('/routes', \App\Infrastructure\Http\Controllers\RouteController::class . ':saveRoute');
        $group->get('/routes', \App\Infrastructure\Http\Controllers\RouteController::class . ':getRoutes');
        
        // Communication Phrases
        $group->get('/phrases', \App\Infrastructure\Http\Controllers\CommunicationController::class . ':getPhrases');
        $group->post('/phrases', \App\Infrastructure\Http\Controllers\CommunicationController::class . ':savePhrase');
        $group->put('/phrases/{id}', \App\Infrastructure\Http\Controllers\CommunicationController::class . ':updatePhrase');
        $group->delete('/phrases/{id}', \App\Infrastructure\Http\Controllers\CommunicationController::class . ':deletePhrase');
    })->add(\App\Infrastructure\Http\Middleware\JwtMiddleware::class);
};
