<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Friends\AddFriend;
use App\Application\Sos\TriggerSosAlert;
use App\Application\Friends\ListFriends;
use App\Application\Friends\UpdateFriend;
use App\Application\Friends\DeleteFriend;

class FriendController
{
    private AddFriend $addFriend;
    private TriggerSosAlert $triggerSosAlert;
    private ListFriends $listFriends;
    private UpdateFriend $updateFriend;
    private DeleteFriend $deleteFriend;

    public function __construct(
        AddFriend $addFriend, 
        TriggerSosAlert $triggerSosAlert,
        ListFriends $listFriends,
        UpdateFriend $updateFriend,
        DeleteFriend $deleteFriend
    ) {
        $this->addFriend = $addFriend;
        $this->triggerSosAlert = $triggerSosAlert;
        $this->listFriends = $listFriends;
        $this->updateFriend = $updateFriend;
        $this->deleteFriend = $deleteFriend;
    }

    public function addFriend(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $data = json_decode((string)$request->getBody(), true);
        
        try {
            $friend = $this->addFriend->execute(
                $userId,
                $data['alias_name'] ?? '',
                $data['phone'] ?? '',
                $data['friend_user_id'] ?? null,
                $data['email'] ?? null,
                $data['is_favorite'] ?? false,
                $data['is_sos_contact'] ?? false
            );
            $response->getBody()->write(json_encode(['status' => 'success', 'message' => 'Contact added', 'id' => $friend->getId()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(201);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['status' => 'error', 'error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }

    public function triggerSos(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $data = json_decode((string)$request->getBody(), true);
        
        $latitude = $data['latitude'] ?? 0.0;
        $longitude = $data['longitude'] ?? 0.0;

        try {
            $success = $this->triggerSosAlert->execute($userId, (float)$latitude, (float)$longitude);
            $response->getBody()->write(json_encode(['status' => 'success', 'success' => $success]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['status' => 'error', 'error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(500);
        }
    }

    public function listFriends(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        
        try {
            $friends = $this->listFriends->execute($userId);
            $response->getBody()->write(json_encode($friends));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['status' => 'error', 'error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(500);
        }
    }

    public function updateFriend(Request $request, Response $response, array $args): Response
    {
        $userId = $request->getAttribute('user_id');
        $friendId = (int)$args['id'];
        $data = json_decode((string)$request->getBody(), true);
        
        try {
            $this->updateFriend->execute($friendId, $userId, $data);
            $response->getBody()->write(json_encode(['status' => 'success', 'message' => 'Contact updated successfully']));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $statusCode = $e->getCode() == 404 ? 404 : 400;
            $response->getBody()->write(json_encode(['status' => 'error', 'error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus($statusCode);
        }
    }

    public function deleteFriend(Request $request, Response $response, array $args): Response
    {
        $userId = $request->getAttribute('user_id');
        $friendId = (int)$args['id'];
        
        try {
            $this->deleteFriend->execute($friendId, $userId);
            $response->getBody()->write(json_encode(['status' => 'success', 'message' => 'Contact deleted successfully']));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['status' => 'error', 'error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }
}
