<?php

namespace App\Application\Friends;

use App\Domain\Repositories\FriendRepositoryInterface;

class ListFriends
{
    private FriendRepositoryInterface $friendRepository;

    public function __construct(FriendRepositoryInterface $friendRepository)
    {
        $this->friendRepository = $friendRepository;
    }

    public function execute(string $ownerUserId): array
    {
        $friends = $this->friendRepository->findAllByOwnerId($ownerUserId);
        
        $result = [];
        foreach ($friends as $friend) {
            $result[] = [
                'id' => $friend->getId(),
                'alias_name' => $friend->getAliasName(),
                'phone' => $friend->getPhone(),
                'friend_user_id' => $friend->getFriendUserId(),
                'email' => $friend->getEmail(),
                'is_favorite' => $friend->isFavorite(),
                'is_sos_contact' => $friend->isSosContact(),
                'created_at' => $friend->getCreatedAt()
            ];
        }
        
        return $result;
    }
}
