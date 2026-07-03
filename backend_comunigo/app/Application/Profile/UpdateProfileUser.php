<?php

namespace App\Application\Profile;

use App\Domain\Repositories\UserRepositoryInterface;
use App\Domain\Repositories\EntityRepositoryInterface;
use App\Domain\Models\AppEntity;

class UpdateProfileUser
{
    private UserRepositoryInterface $userRepository;
    private EntityRepositoryInterface $entityRepository;

    public function __construct(UserRepositoryInterface $userRepository, EntityRepositoryInterface $entityRepository)
    {
        $this->userRepository = $userRepository;
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId, array $data): array
    {
        $user = $this->userRepository->findById($userId);
        if (!$user) {
            throw new \Exception("User not found", 404);
        }

        if (isset($data['name'])) {
            $user->setName($data['name']);
        }
        if (isset($data['phone'])) {
            $user->setPhone($data['phone']);
        }
        if (isset($data['language'])) {
            $user->setLanguage($data['language']);
        }
        if (isset($data['firebase_token'])) {
            $user->setFirebaseToken($data['firebase_token']);
        }
        
        $this->userRepository->update($user);

        $medicalInfoData = $data['medical_info'] ?? [];
        if (isset($data['address'])) $medicalInfoData['address'] = $data['address'];
        if (isset($data['emergency_contact_name'])) $medicalInfoData['emergency_contact_name'] = $data['emergency_contact_name'];
        if (isset($data['emergency_contact_phone'])) $medicalInfoData['emergency_contact_phone'] = $data['emergency_contact_phone'];
        if (isset($data['blood_type'])) $medicalInfoData['blood_type'] = $data['blood_type'];
        if (isset($data['disability'])) $medicalInfoData['disability'] = $data['disability'];
        if (isset($data['disability_level'])) $medicalInfoData['disability_level'] = $data['disability_level'];

        $medicalInfoToReturn = null;
        if (!empty($medicalInfoData)) {
            $medicalInfos = $this->entityRepository->findByOwnerAndType($userId, 'medical_info');
            if (empty($medicalInfos)) {
                $entity = new AppEntity($userId, 'medical_info', $medicalInfoData);
                $this->entityRepository->save($entity);
                $medicalInfoToReturn = $medicalInfoData;
            } else {
                $entity = $medicalInfos[0];
                $mergedMetadata = array_merge($entity->getMetadata(), $medicalInfoData);
                
                $updatedEntity = new AppEntity(
                    $entity->getOwnerUserId(),
                    $entity->getEntityType(),
                    $mergedMetadata,
                    $entity->getCreatedAt(),
                    $entity->getId()
                );
                $this->entityRepository->update($updatedEntity);
                $medicalInfoToReturn = $mergedMetadata;
            }
        }

        $response = [
            'name' => $user->getName(),
            'phone' => $user->getPhone(),
            'language' => $user->getLanguage(),
            'updated_at' => date('Y-m-d H:i:s')
        ];
        
        if ($medicalInfoToReturn !== null) {
            $response['medical_info'] = $medicalInfoToReturn;
            $response['address'] = $medicalInfoToReturn['address'] ?? null;
            $response['emergency_contact_name'] = $medicalInfoToReturn['emergency_contact_name'] ?? null;
            $response['emergency_contact_phone'] = $medicalInfoToReturn['emergency_contact_phone'] ?? null;
            $response['blood_type'] = $medicalInfoToReturn['blood_type'] ?? null;
            $response['disability'] = $medicalInfoToReturn['disability'] ?? null;
            $response['disability_level'] = $medicalInfoToReturn['disability_level'] ?? null;
        }

        return $response;
    }
}
