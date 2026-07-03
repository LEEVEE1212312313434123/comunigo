<?php

namespace App\Domain\Repositories;

use App\Domain\Models\Friend;

interface FriendRepositoryInterface
{
    public function findById(int $id): ?Friend;
    public function save(Friend $friend): Friend;
    
    /**
     * @return Friend[]
     */
    public function findSosContactsByOwnerId(string $ownerUserId): array;
    
    /**
     * @return Friend[]
     */
    public function findAllByOwnerId(string $ownerUserId): array;
    
    public function update(Friend $friend): void;
    public function delete(int $id, string $ownerUserId): void;
}
