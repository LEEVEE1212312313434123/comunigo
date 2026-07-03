<?php

namespace App\Domain\Models;

class User
{
    private ?string $id;
    private string $name;
    private string $email;
    private string $passwordHash;
    private string $phone;
    private string $language;
    private ?string $firebaseToken;
    private ?string $createdAt;
    
    public function __construct(
        string $name,
        string $email,
        string $passwordHash,
        string $phone,
        string $language = 'es',
        ?string $firebaseToken = null,
        ?string $id = null,
        ?string $createdAt = null
    ) {
        $this->name = $name;
        $this->email = $email;
        $this->passwordHash = $passwordHash;
        $this->phone = $phone;
        $this->language = $language;
        $this->firebaseToken = $firebaseToken;
        $this->id = $id;
        $this->createdAt = $createdAt;
    }

    public function getId(): ?string { return $this->id; }
    public function getName(): string { return $this->name; }
    public function getEmail(): string { return $this->email; }
    public function getPasswordHash(): string { return $this->passwordHash; }
    public function getPhone(): string { return $this->phone; }
    public function getLanguage(): string { return $this->language; }
    public function getFirebaseToken(): ?string { return $this->firebaseToken; }
    public function getCreatedAt(): ?string { return $this->createdAt; }

    public function setName(string $name): void { $this->name = $name; }
    public function setPhone(string $phone): void { $this->phone = $phone; }
    public function setFirebaseToken(?string $token): void { $this->firebaseToken = $token; }
    public function setLanguage(string $language): void { $this->language = $language; }
}
