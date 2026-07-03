<?php

namespace App\Infrastructure\Persistence\Mysql;

use App\Domain\Models\AppEntity;
use App\Domain\Repositories\EntityRepositoryInterface;
use PDO;

class MysqlEntityRepository implements EntityRepositoryInterface
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function findById(int $id): ?AppEntity
    {
        $stmt = $this->pdo->prepare('SELECT id, owner_user_id, entity_type, metadata, created_at FROM app_entities WHERE id = :id');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();

        if (!$row) return null;

        return new AppEntity(
            $row['owner_user_id'],
            $row['entity_type'],
            json_decode($row['metadata'], true) ?: [],
            $row['created_at'],
            $row['id']
        );
    }

    public function save(AppEntity $entity): AppEntity
    {
        $stmt = $this->pdo->prepare(
            'INSERT INTO app_entities (owner_user_id, entity_type, metadata) VALUES (:owner_user_id, :entity_type, :metadata)'
        );
        $stmt->execute([
            'owner_user_id' => $entity->getOwnerUserId(),
            'entity_type' => $entity->getEntityType(),
            'metadata' => json_encode($entity->getMetadata())
        ]);
        
        $id = (int)$this->pdo->lastInsertId();
        return new AppEntity(
            $entity->getOwnerUserId(),
            $entity->getEntityType(),
            $entity->getMetadata(),
            $entity->getCreatedAt(),
            $id
        );
    }

    public function update(AppEntity $entity): bool
    {
        $stmt = $this->pdo->prepare(
            'UPDATE app_entities SET metadata = :metadata WHERE id = :id'
        );
        return $stmt->execute([
            'metadata' => json_encode($entity->getMetadata()),
            'id' => $entity->getId()
        ]);
    }

    public function delete(int $id, string $ownerId): bool
    {
        $stmt = $this->pdo->prepare('DELETE FROM app_entities WHERE id = :id AND owner_user_id = :ownerId');
        return $stmt->execute(['id' => $id, 'ownerId' => $ownerId]);
    }

    public function findByOwnerAndType(string $ownerId, string $type): array
    {
        $stmt = $this->pdo->prepare('SELECT id, owner_user_id, entity_type, metadata, created_at FROM app_entities WHERE owner_user_id = :owner AND entity_type = :type ORDER BY created_at DESC');
        $stmt->execute(['owner' => $ownerId, 'type' => $type]);
        $rows = $stmt->fetchAll();

        return $this->mapRowsToEntities($rows);
    }

    public function findRecentByOwnerAndType(string $ownerId, string $type, int $limit): array
    {
        $stmt = $this->pdo->prepare('SELECT id, owner_user_id, entity_type, metadata, created_at FROM app_entities WHERE owner_user_id = :owner AND entity_type = :type ORDER BY created_at DESC LIMIT :limit');
        $stmt->bindValue(':owner', $ownerId, PDO::PARAM_STR);
        $stmt->bindValue(':type', $type, PDO::PARAM_STR);
        $stmt->bindValue(':limit', $limit, PDO::PARAM_INT);
        $stmt->execute();
        $rows = $stmt->fetchAll();

        // Para chat history es útil devolverlos en orden cronológico correcto (ascendente), así que los revertimos
        $entities = $this->mapRowsToEntities($rows);
        return array_reverse($entities);
    }

    private function mapRowsToEntities(array $rows): array
    {
        $entities = [];
        foreach ($rows as $row) {
            $entities[] = new AppEntity(
                $row['owner_user_id'],
                $row['entity_type'],
                json_decode($row['metadata'], true) ?: [],
                $row['created_at'],
                $row['id']
            );
        }
        return $entities;
    }
}
