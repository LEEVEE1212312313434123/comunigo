<?php

namespace App\Infrastructure\Persistence\Mysql;

use App\Domain\Models\Friend;
use App\Domain\Repositories\FriendRepositoryInterface;
use PDO;

class MysqlFriendRepository implements FriendRepositoryInterface
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function findById(int $id): ?Friend
    {
        $stmt = $this->pdo->prepare('SELECT * FROM friends WHERE id = :id');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();

        if (!$row) return null;

        return new Friend(
            $row['owner_user_id'],
            $row['alias_name'],
            $row['phone'],
            $row['friend_user_id'],
            $row['email'],
            (bool)$row['is_favorite'],
            (bool)$row['is_sos_contact'],
            $row['created_at'],
            $row['id']
        );
    }

    public function save(Friend $friend): Friend
    {
        $stmt = $this->pdo->prepare(
            'INSERT INTO friends (owner_user_id, friend_user_id, alias_name, email, phone, is_favorite, is_sos_contact) 
             VALUES (:owner, :friend, :alias, :email, :phone, :fav, :sos)'
        );
        $stmt->execute([
            'owner' => $friend->getOwnerUserId(),
            'friend' => $friend->getFriendUserId(),
            'alias' => $friend->getAliasName(),
            'email' => $friend->getEmail(),
            'phone' => $friend->getPhone(),
            'fav' => $friend->isFavorite() ? 1 : 0,
            'sos' => $friend->isSosContact() ? 1 : 0
        ]);
        
        $id = (int)$this->pdo->lastInsertId();
        
        return new Friend(
            $friend->getOwnerUserId(),
            $friend->getAliasName(),
            $friend->getPhone(),
            $friend->getFriendUserId(),
            $friend->getEmail(),
            $friend->isFavorite(),
            $friend->isSosContact(),
            $friend->getCreatedAt(),
            $id
        );
    }

    /**
     * @return Friend[]
     */
    public function findSosContactsByOwnerId(string $ownerUserId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM friends WHERE owner_user_id = :owner AND is_sos_contact = 1');
        $stmt->execute(['owner' => $ownerUserId]);
        $rows = $stmt->fetchAll();

        $friends = [];
        foreach ($rows as $row) {
            $friends[] = new Friend(
                $row['owner_user_id'],
                $row['alias_name'],
                $row['phone'],
                $row['friend_user_id'],
                $row['email'],
                (bool)$row['is_favorite'],
                (bool)$row['is_sos_contact'],
                $row['created_at'],
                $row['id']
            );
        }
        
        return $friends;
    }

    /**
     * @return Friend[]
     */
    public function findAllByOwnerId(string $ownerUserId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM friends WHERE owner_user_id = :owner ORDER BY id DESC');
        $stmt->execute(['owner' => $ownerUserId]);
        $rows = $stmt->fetchAll();

        $friends = [];
        foreach ($rows as $row) {
            $friends[] = new Friend(
                $row['owner_user_id'],
                $row['alias_name'],
                $row['phone'],
                $row['friend_user_id'],
                $row['email'],
                (bool)$row['is_favorite'],
                (bool)$row['is_sos_contact'],
                $row['created_at'],
                $row['id']
            );
        }
        
        return $friends;
    }

    public function update(Friend $friend): void
    {
        $stmt = $this->pdo->prepare(
            'UPDATE friends 
             SET alias_name = :alias, email = :email, phone = :phone, 
                 is_favorite = :fav, is_sos_contact = :sos 
             WHERE id = :id AND owner_user_id = :owner'
        );
        $stmt->execute([
            'id' => $friend->getId(),
            'owner' => $friend->getOwnerUserId(),
            'alias' => $friend->getAliasName(),
            'email' => $friend->getEmail(),
            'phone' => $friend->getPhone(),
            'fav' => $friend->isFavorite() ? 1 : 0,
            'sos' => $friend->isSosContact() ? 1 : 0
        ]);
    }

    public function delete(int $id, string $ownerUserId): void
    {
        $stmt = $this->pdo->prepare('DELETE FROM friends WHERE id = :id AND owner_user_id = :owner');
        $stmt->execute(['id' => $id, 'owner' => $ownerUserId]);
    }
}
