<?php

namespace App\Application\Auth;

use App\Domain\Repositories\UserRepositoryInterface;

class LoginUser
{
    private UserRepositoryInterface $userRepository;

    public function __construct(UserRepositoryInterface $userRepository)
    {
        $this->userRepository = $userRepository;
    }

    public function execute(string $email, string $password): ?array
    {
        $user = $this->userRepository->findByEmail($email);

        if (!$user) {
            return null;
        }

        if (password_verify($password, $user->getPasswordHash())) {
            $uuid = $user->getId();
            
            if (empty($uuid)) {
                throw new \Exception("Database inconsistency: User ID is empty for email " . $email);
            }

            return [
                'user_id' => $uuid,
                'sub' => $uuid, // Se garantiza que viaja el UUID real
                'email' => $user->getEmail(),
                'name' => $user->getName()
            ];
        }

        return null;
    }
}
