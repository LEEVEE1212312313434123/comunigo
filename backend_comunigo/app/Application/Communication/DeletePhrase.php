<?php

namespace App\Application\Communication;

use App\Domain\Repositories\EntityRepositoryInterface;
use Exception;

class DeletePhrase
{
    private EntityRepositoryInterface $entityRepository;

    public function __construct(EntityRepositoryInterface $entityRepository)
    {
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId, int $phraseId): bool
    {
        $entity = $this->entityRepository->findById($phraseId);

        if (!$entity || $entity->getOwnerUserId() !== $userId || $entity->getEntityType() !== 'phrase') {
            throw new Exception("Frase no encontrada o sin permisos");
        }

        return $this->entityRepository->delete($phraseId, $userId);
    }
}
