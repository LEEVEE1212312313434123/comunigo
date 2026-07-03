<?php

namespace App\Domain\Repositories;

use App\Domain\Models\AppEntity;

interface EntityRepositoryInterface
{
    public function findById(int $id): ?AppEntity;
    public function save(AppEntity $entity): AppEntity;
    public function update(AppEntity $entity): bool;
    public function delete(int $id, string $ownerId): bool;
    
    /**
     * @return AppEntity[]
     */
    public function findByOwnerAndType(string $ownerId, string $type): array;
    
    /**
     * @return AppEntity[]
     */
    public function findRecentByOwnerAndType(string $ownerId, string $type, int $limit): array;
}
