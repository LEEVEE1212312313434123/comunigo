<?php

namespace App\Domain\Models;

class Friend
{
    private ?int $id;
    private string $ownerUserId;
    private ?string $friendUserId;
    private string $aliasName;
    private ?string $email;
    private string $phone;
    private bool $isFavorite;
    private bool $isSosContact;
    private ?string $createdAt;
    
    public function __construct(
        string $ownerUserId,
        string $aliasName,
        string $phone,
        ?string $friendUserId = null,
        ?string $email = null,
        bool $isFavorite = false,
        bool $isSosContact = false,
        ?string $createdAt = null,
        ?int $id = null
    ) {
        $this->ownerUserId = $ownerUserId;
        $this->aliasName = $aliasName;
        $this->phone = $phone;
        $this->friendUserId = $friendUserId;
        $this->email = $email;
        $this->isFavorite = $isFavorite;
        $this->isSosContact = $isSosContact;
        $this->createdAt = $createdAt;
        $this->id = $id;
    }

    public function getId(): ?int { return $this->id; }
    public function getOwnerUserId(): string { return $this->ownerUserId; }
    public function getFriendUserId(): ?string { return $this->friendUserId; }
    public function getAliasName(): string { return $this->aliasName; }
    public function getEmail(): ?string { return $this->email; }
    public function getPhone(): string { return $this->phone; }
    public function isFavorite(): bool { return $this->isFavorite; }
    public function isSosContact(): bool { return $this->isSosContact; }
    public function getCreatedAt(): ?string { return $this->createdAt; }
}
