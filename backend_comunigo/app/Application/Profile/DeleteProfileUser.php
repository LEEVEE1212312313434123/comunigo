<?php

namespace App\Application\Profile;

use App\Domain\Repositories\UserRepositoryInterface;

class DeleteProfileUser
{
    private UserRepositoryInterface $userRepository;

    public function __construct(UserRepositoryInterface $userRepository)
    {
        $this->userRepository = $userRepository;
    }

    public function execute(string $userId): bool
    {
        $user = $this->userRepository->findById($userId);
        if (!$user) {
            throw new \Exception("User not found", 404);
        }

        return $this->userRepository->delete($userId);
    }
}
