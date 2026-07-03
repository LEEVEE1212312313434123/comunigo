<?php

namespace App\Application\Friends;

use App\Domain\Models\Friend;
use App\Domain\Repositories\FriendRepositoryInterface;

class AddFriend
{
    private FriendRepositoryInterface $friendRepository;

    public function __construct(FriendRepositoryInterface $friendRepository)
    {
        $this->friendRepository = $friendRepository;
    }

    public function execute(string $ownerUserId, string $aliasName, string $phone, ?string $friendUserId = null, ?string $email = null, bool $isFavorite = false, bool $isSosContact = false): Friend
    {
        $friend = new Friend($ownerUserId, $aliasName, $phone, $friendUserId, $email, $isFavorite, $isSosContact);
        return $this->friendRepository->save($friend);
    }
}
