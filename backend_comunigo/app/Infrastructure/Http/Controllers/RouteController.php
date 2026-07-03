<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Maps\SaveRoute;
use App\Application\Maps\ListRoutes;

class RouteController
{
    private SaveRoute $saveRoute;
    private ListRoutes $listRoutes;

    public function __construct(SaveRoute $saveRoute, ListRoutes $listRoutes)
    {
        $this->saveRoute = $saveRoute;
        $this->listRoutes = $listRoutes;
    }

    public function saveRoute(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $body = $request->getParsedBody();

        if (!$body) {
            $body = json_decode((string)$request->getBody(), true);
        }

        $entity = $this->saveRoute->execute($userId, $body ?: []);

        $payload = [
            'id' => $entity->getId(),
            'metadata' => $entity->getMetadata(),
            'created_at' => $entity->getCreatedAt()
        ];

        $response->getBody()->write(json_encode($payload));
        return $response->withHeader('Content-Type', 'application/json')->withStatus(201);
    }

    public function getRoutes(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        
        $entities = $this->listRoutes->execute($userId);
        
        $payload = array_map(function($e) {
            return [
                'id' => $e->getId(),
                'metadata' => $e->getMetadata(),
                'created_at' => $e->getCreatedAt()
            ];
        }, $entities);

        $response->getBody()->write(json_encode($payload));
        return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
    }
}
