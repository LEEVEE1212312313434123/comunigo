<?php

namespace App\Application\Maps;

use App\Domain\Models\AppEntity;
use App\Domain\Repositories\EntityRepositoryInterface;

class ListRoutes
{
    private EntityRepositoryInterface $entityRepository;

    public function __construct(EntityRepositoryInterface $entityRepository)
    {
        $this->entityRepository = $entityRepository;
    }

    /**
     * @return AppEntity[]
     */
    public function execute(string $userId): array
    {
        return $this->entityRepository->findByOwnerAndType($userId, 'saved_route');
    }
}
