<?php

namespace App\Application\Auth;

use App\Domain\Models\User;
use App\Domain\Repositories\UserRepositoryInterface;

class RegisterUser
{
    private UserRepositoryInterface $userRepository;

    public function __construct(UserRepositoryInterface $userRepository)
    {
        $this->userRepository = $userRepository;
    }

    public function execute(string $name, string $email, string $password, string $phone, ?string $id = null): User
    {
        if ($this->userRepository->findByEmail($email)) {
            throw new \Exception("User already exists with this email.", 400);
        }

        if (!$id) {
            // Generación nativa de UUIDv4
            $data = random_bytes(16);
            $data[6] = chr(ord($data[6]) & 0x0f | 0x40); // set version to 0100
            $data[8] = chr(ord($data[8]) & 0x3f | 0x80); // set bits 6-7 to 10
            $id = vsprintf('%s%s-%s-%s-%s-%s%s%s', str_split(bin2hex($data), 4));
        }

        $hashedPassword = password_hash($password, PASSWORD_BCRYPT);
        $user = new User($name, $email, $hashedPassword, $phone, 'es', null, $id);
        
        return $this->userRepository->save($user);
    }
}
