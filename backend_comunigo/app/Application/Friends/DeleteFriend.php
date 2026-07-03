<?php

namespace App\Application\Friends;

use App\Domain\Repositories\FriendRepositoryInterface;

class DeleteFriend
{
    private FriendRepositoryInterface $friendRepository;

    public function __construct(FriendRepositoryInterface $friendRepository)
    {
        $this->friendRepository = $friendRepository;
    }

    public function execute(int $friendId, string $ownerUserId): void
    {
        $this->friendRepository->delete($friendId, $ownerUserId);
    }
}
