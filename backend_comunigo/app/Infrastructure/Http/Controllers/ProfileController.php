<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Profile\GetProfileUser;
use App\Application\Profile\UpdateProfileUser;
use App\Application\Profile\DeleteProfileUser;

class ProfileController
{
    private GetProfileUser $getProfileUser;
    private UpdateProfileUser $updateProfileUser;
    private DeleteProfileUser $deleteProfileUser;

    public function __construct(GetProfileUser $getProfileUser, UpdateProfileUser $updateProfileUser, DeleteProfileUser $deleteProfileUser)
    {
        $this->getProfileUser = $getProfileUser;
        $this->updateProfileUser = $updateProfileUser;
        $this->deleteProfileUser = $deleteProfileUser;
    }

    public function getProfile(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        
        try {
            $profileData = $this->getProfileUser->execute($userId);
            $response->getBody()->write(json_encode([
                'status' => 'success',
                'data' => $profileData
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'code' => 'NOT_FOUND',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(404);
        }
    }

    public function updateProfile(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $data = json_decode((string)$request->getBody(), true);
        
        try {
            $updatedData = $this->updateProfileUser->execute($userId, $data);
            $response->getBody()->write(json_encode([
                'status' => 'success',
                'message' => 'Perfil actualizado correctamente',
                'data' => $updatedData
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'code' => 'UPDATE_ERROR',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }

    public function deleteProfile(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        
        try {
            $this->deleteProfileUser->execute($userId);
            $response->getBody()->write(json_encode([
                'status' => 'success',
                'message' => 'La cuenta y todos sus datos asociados han sido eliminados permanentemente.'
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'code' => 'DELETE_ERROR',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }
}
