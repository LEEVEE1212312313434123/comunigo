<?php

namespace App\Application\Communication;

use App\Domain\Repositories\EntityRepositoryInterface;
use Exception;

class UpdatePhrase
{
    private EntityRepositoryInterface $entityRepository;

    public function __construct(EntityRepositoryInterface $entityRepository)
    {
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId, int $phraseId, array $phraseData): bool
    {
        $entity = $this->entityRepository->findById($phraseId);

        if (!$entity || $entity->getOwnerUserId() !== $userId || $entity->getEntityType() !== 'phrase') {
            throw new Exception("Frase no encontrada o sin permisos");
        }

        $metadata = $entity->getMetadata();

        if (isset($phraseData['text'])) {
            $metadata['text'] = $phraseData['text'];
        }
        if (isset($phraseData['is_favorite'])) {
            $metadata['is_favorite'] = $phraseData['is_favorite'];
        }
        if (isset($phraseData['position'])) {
            $metadata['position'] = $phraseData['position'];
        }

        $updatedEntity = new \App\Domain\Models\AppEntity(
            $entity->getOwnerUserId(),
            $entity->getEntityType(),
            $metadata,
            $entity->getCreatedAt(),
            $entity->getId()
        );

        return $this->entityRepository->update($updatedEntity);
    }
}
