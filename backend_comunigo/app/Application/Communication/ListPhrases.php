<?php

namespace App\Application\Communication;

use App\Domain\Repositories\EntityRepositoryInterface;

class ListPhrases
{
    private EntityRepositoryInterface $entityRepository;

    public function __construct(EntityRepositoryInterface $entityRepository)
    {
        $this->entityRepository = $entityRepository;
    }

    public function execute(string $userId): array
    {
        return $this->entityRepository->findByOwnerAndType($userId, 'phrase');
    }
}
