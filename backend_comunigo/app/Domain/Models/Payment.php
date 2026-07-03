<?php

namespace App\Domain\Models;

class Payment
{
    private ?string $id;
    private string $senderUserId;
    private string $receiverUserId;
    private float $amount;
    private string $paymentMethod; // 'nfc', 'qr'
    private string $status; // 'pending', 'completed', 'failed'
    private ?array $metadata;
    private ?string $createdAt;
    
    public function __construct(
        string $senderUserId,
        string $receiverUserId,
        float $amount,
        string $paymentMethod,
        string $status = 'completed',
        ?array $metadata = null,
        ?string $createdAt = null,
        ?string $id = null
    ) {
        $this->senderUserId = $senderUserId;
        $this->receiverUserId = $receiverUserId;
        $this->amount = $amount;
        $this->paymentMethod = $paymentMethod;
        $this->status = $status;
        $this->metadata = $metadata;
        $this->createdAt = $createdAt;
        $this->id = $id;
    }

    public function getId(): ?string { return $this->id; }
    public function getSenderUserId(): string { return $this->senderUserId; }
    public function getReceiverUserId(): string { return $this->receiverUserId; }
    public function getAmount(): float { return $this->amount; }
    public function getPaymentMethod(): string { return $this->paymentMethod; }
    public function getStatus(): string { return $this->status; }
    public function getMetadata(): ?array { return $this->metadata; }
    public function getCreatedAt(): ?string { return $this->createdAt; }
    
    public function complete(): void { $this->status = 'completed'; }
    public function fail(): void { $this->status = 'failed'; }
}
