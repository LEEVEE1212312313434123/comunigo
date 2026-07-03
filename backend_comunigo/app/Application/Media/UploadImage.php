<?php

namespace App\Application\Media;

use App\Domain\Repositories\StorageRepositoryInterface;
use App\Domain\Repositories\EntityRepositoryInterface;
use App\Domain\Models\AppEntity;

class UploadImage
{
    private StorageRepositoryInterface $storage;
    private EntityRepositoryInterface $entityRepository;

    public function __construct(StorageRepositoryInterface $storage, EntityRepositoryInterface $entityRepository)
    {
        $this->storage = $storage;
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId, string $tempFilePath, string $originalFilename): string
    {
        $filename = uniqid('user_' . $userId . '_') . '_' . basename($originalFilename);
        $publicUrl = $this->storage->store($tempFilePath, $filename);

        $medicalInfos = $this->entityRepository->findByOwnerAndType($userId, 'medical_info');
        
        if (!empty($medicalInfos)) {
            $entity = $medicalInfos[0];
            $metadata = $entity->getMetadata();
            $metadata['profile_picture_filename'] = $filename;
            
            // Recrear o usar setter (como no hay setter, recreamos el objeto con el ID)
            $updatedEntity = new AppEntity(
                $entity->getOwnerUserId(),
                $entity->getEntityType(),
                $metadata,
                $entity->getCreatedAt(),
                $entity->getId()
            );
            $this->entityRepository->update($updatedEntity);
        } else {
            $newEntity = new AppEntity($userId, 'medical_info', ['profile_picture_filename' => $filename]);
            $this->entityRepository->save($newEntity);
        }

        return $filename;
    }
}
