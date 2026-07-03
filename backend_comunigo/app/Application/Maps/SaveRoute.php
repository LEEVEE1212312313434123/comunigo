<?php

namespace App\Application\Maps;

use App\Domain\Models\AppEntity;
use App\Domain\Repositories\EntityRepositoryInterface;
use Exception;

class SaveRoute
{
    private EntityRepositoryInterface $entityRepository;

    public function __construct(EntityRepositoryInterface $entityRepository)
    {
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId, array $routeData): AppEntity
    {
        if (empty($routeData['name']) || empty($routeData['points'])) {
            throw new Exception("Faltan datos requeridos (name, points)");
        }

        // Format metadata according to app_entities json expectation
        $metadata = [
            'name' => $routeData['name'],
            'points' => $routeData['points'],
            'distance_meters' => $routeData['distance_meters'] ?? 0,
            'duration_seconds' => $routeData['duration_seconds'] ?? 0,
            'type' => $routeData['type'] ?? 'track'
        ];

        $entity = new AppEntity(
            $userId,
            'saved_route',
            $metadata
        );

        return $this->entityRepository->save($entity);
    }
}
