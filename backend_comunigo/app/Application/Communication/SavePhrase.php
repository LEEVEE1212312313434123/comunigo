<?php

namespace App\Application\Communication;

use App\Domain\Models\AppEntity;
use App\Domain\Repositories\EntityRepositoryInterface;
use Exception;

class SavePhrase
{
    private EntityRepositoryInterface $entityRepository;

    public function __construct(EntityRepositoryInterface $entityRepository)
    {
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId, array $phraseData): AppEntity
    {
        if (empty($phraseData['text'])) {
            throw new Exception("Falta el texto de la frase");
        }

        $metadata = [
            'text' => $phraseData['text'],
            'is_favorite' => $phraseData['is_favorite'] ?? false,
            'position' => $phraseData['position'] ?? 0
        ];

        $entity = new AppEntity(
            $userId,
            'phrase',
            $metadata
        );

        return $this->entityRepository->save($entity);
    }
}
