<?php

namespace App\Domain\Models;

class AppEntity
{
    private ?int $id;
    private string $ownerUserId;
    private string $entityType; // 'phrase', 'saved_route', 'chat_message', 'medical_info'
    private array $metadata;
    private ?string $createdAt;
    
    public function __construct(
        string $ownerUserId,
        string $entityType,
        array $metadata,
        ?string $createdAt = null,
        ?int $id = null
    ) {
        $this->ownerUserId = $ownerUserId;
        $this->entityType = $entityType;
        $this->metadata = $metadata;
        $this->createdAt = $createdAt;
        $this->id = $id;
    }

    public function getId(): ?int { return $this->id; }
    public function getOwnerUserId(): string { return $this->ownerUserId; }
    public function getEntityType(): string { return $this->entityType; }
    public function getMetadata(): array { return $this->metadata; }
    public function getCreatedAt(): ?string { return $this->createdAt; }
}
