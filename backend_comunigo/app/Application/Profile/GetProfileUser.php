<?php

namespace App\Application\Profile;

use App\Domain\Repositories\UserRepositoryInterface;
use App\Domain\Repositories\EntityRepositoryInterface;

class GetProfileUser
{
    private UserRepositoryInterface $userRepository;
    private EntityRepositoryInterface $entityRepository;

    public function __construct(UserRepositoryInterface $userRepository, EntityRepositoryInterface $entityRepository)
    {
        $this->userRepository = $userRepository;
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId): array
    {
        $user = $this->userRepository->findById($userId);
        if (!$user) {
            throw new \Exception("User not found", 404);
        }

        // Buscar información adicional en app_entities
        $medicalInfos = $this->entityRepository->findByOwnerAndType($userId, 'medical_info');
        $metadata = !empty($medicalInfos) ? $medicalInfos[0]->getMetadata() : [];

        return [
            'id' => $user->getId(),
            'name' => $user->getName(),
            'email' => $user->getEmail(),
            'phone' => $user->getPhone(),
            'language' => $user->getLanguage(),
            'profile_image_url' => $metadata['profile_picture_filename'] ?? ($metadata['profile_picture_url'] ?? null),
            'address' => $metadata['address'] ?? null,
            'emergency_contact_name' => $metadata['emergency_contact_name'] ?? null,
            'emergency_contact_phone' => $metadata['emergency_contact_phone'] ?? null,
            'blood_type' => $metadata['blood_type'] ?? null,
            'disability' => $metadata['disability'] ?? null,
            'disability_level' => $metadata['disability_level'] ?? null,
            'medical_info' => $metadata,
            'created_at' => $user->getCreatedAt()
        ];
    }
}
