<?php

namespace App\Infrastructure\Persistence\Mysql;

use App\Domain\Models\User;
use App\Domain\Repositories\UserRepositoryInterface;
use PDO;

class MysqlUserRepository implements UserRepositoryInterface
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function findById(string $id): ?User
    {
        $stmt = $this->pdo->prepare('SELECT id, name, email, password_hash, phone, language, firebase_token, created_at FROM users WHERE id = :id');
        $stmt->execute(['id' => $id]);
        $userRow = $stmt->fetch();

        if (!$userRow) return null;

        $id = $userRow['id'];

        return new User(
            $userRow['name'],
            $userRow['email'],
            $userRow['password_hash'],
            $userRow['phone'],
            $userRow['language'] ?? 'es',
            $userRow['firebase_token'] ?? null,
            $id,
            $userRow['created_at']
        );
    }

    public function findByEmail(string $email): ?User
    {
        $stmt = $this->pdo->prepare('SELECT id, name, email, password_hash, phone, language, firebase_token, created_at FROM users WHERE email = :email');
        $stmt->execute(['email' => $email]);
        $userRow = $stmt->fetch();

        if (!$userRow) return null;

        $id = $userRow['id'];

        return new User(
            $userRow['name'],
            $userRow['email'],
            $userRow['password_hash'],
            $userRow['phone'],
            $userRow['language'] ?? 'es',
            $userRow['firebase_token'] ?? null,
            $id,
            $userRow['created_at']
        );
    }

    public function save(User $user): User
    {
        $stmt = $this->pdo->prepare(
            'INSERT INTO users (id, name, email, password_hash, phone, language, firebase_token) 
             VALUES (:id, :name, :email, :password_hash, :phone, :language, :firebase_token)'
        );
        
        $stmt->execute([
            'id' => $user->getId(),
            'name' => $user->getName(),
            'email' => $user->getEmail(),
            'password_hash' => $user->getPasswordHash(),
            'phone' => $user->getPhone(),
            'language' => $user->getLanguage(),
            'firebase_token' => $user->getFirebaseToken()
        ]);
        
        return $user; // Return the user since ID is already generated in use case
    }

    public function update(User $user): bool
    {
        $stmt = $this->pdo->prepare(
            'UPDATE users SET name = :name, phone = :phone, language = :language, firebase_token = :firebase_token WHERE id = :id'
        );
        
        return $stmt->execute([
            'name' => $user->getName(),
            'phone' => $user->getPhone(),
            'language' => $user->getLanguage(),
            'firebase_token' => $user->getFirebaseToken(),
            'id' => $user->getId()
        ]);
    }

    public function delete(string $id): bool
    {
        $stmt = $this->pdo->prepare('DELETE FROM users WHERE id = :id');
        return $stmt->execute(['id' => $id]);
    }
}
