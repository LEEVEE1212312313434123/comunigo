<?php

namespace App\Application\Friends;

use App\Domain\Models\Friend;
use App\Domain\Repositories\FriendRepositoryInterface;

class UpdateFriend
{
    private FriendRepositoryInterface $friendRepository;

    public function __construct(FriendRepositoryInterface $friendRepository)
    {
        $this->friendRepository = $friendRepository;
    }

    public function execute(int $id, string $ownerUserId, array $data): void
    {
        $friend = $this->friendRepository->findById($id);
        if (!$friend || $friend->getOwnerUserId() !== $ownerUserId) {
            throw new \Exception("Contact not found or unauthorized", 404);
        }

        $isFavorite = $data['is_favorite'] ?? $friend->isFavorite();
        $isSosContact = $data['is_sos_contact'] ?? $friend->isSosContact();
        $aliasName = $data['alias_name'] ?? $friend->getAliasName();
        $phone = $data['phone'] ?? $friend->getPhone();
        $email = $data['email'] ?? $friend->getEmail();

        $updatedFriend = new Friend(
            $ownerUserId,
            $aliasName,
            $phone,
            $friend->getFriendUserId(),
            $email,
            (bool)$isFavorite,
            (bool)$isSosContact,
            $friend->getCreatedAt(),
            $id
        );

        $this->friendRepository->update($updatedFriend);
    }
}
