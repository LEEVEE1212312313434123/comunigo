<?php

namespace App\Infrastructure\Persistence\Mysql;

use App\Domain\Models\Payment;
use App\Domain\Repositories\PaymentRepositoryInterface;
use PDO;

class MysqlPaymentRepository implements PaymentRepositoryInterface
{
    private PDO $pdo;

    public function __construct(PDO $pdo)
    {
        $this->pdo = $pdo;
    }

    public function findById(string $id): ?Payment
    {
        $stmt = $this->pdo->prepare('SELECT id, sender_user_id, receiver_user_id, amount, payment_method, status, metadata, created_at FROM payments WHERE id = :id');
        $stmt->execute(['id' => $id]);
        $row = $stmt->fetch();

        if (!$row) return null;

        return new Payment(
            $row['sender_user_id'],
            $row['receiver_user_id'],
            $row['amount'],
            $row['payment_method'],
            $row['status'],
            $row['metadata'] ? json_decode($row['metadata'], true) : null,
            $row['created_at'],
            $row['id']
        );
    }

    public function findByUserId(string $userId): array
    {
        $stmt = $this->pdo->prepare('SELECT * FROM payments WHERE sender_user_id = :id1 OR receiver_user_id = :id2 ORDER BY created_at DESC');
        $stmt->execute(['id1' => $userId, 'id2' => $userId]);
        $rows = $stmt->fetchAll();

        $payments = [];
        foreach ($rows as $row) {
            $payments[] = new Payment(
                $row['sender_user_id'],
                $row['receiver_user_id'],
                $row['amount'],
                $row['payment_method'],
                $row['status'],
                $row['metadata'] ? json_decode($row['metadata'], true) : null,
                $row['created_at'],
                $row['id']
            );
        }
        return $payments;
    }

    public function save(Payment $payment): Payment
    {
        $id = $payment->getId();
        if (!$id) {
            $data = random_bytes(16);
            $data[6] = chr(ord($data[6]) & 0x0f | 0x40);
            $data[8] = chr(ord($data[8]) & 0x3f | 0x80);
            $id = vsprintf('%s%s-%s-%s-%s-%s%s%s', str_split(bin2hex($data), 4));
        }

        $stmt = $this->pdo->prepare(
            'INSERT INTO payments (id, sender_user_id, receiver_user_id, amount, payment_method, status, metadata) 
             VALUES (:id, :sender_user_id, :receiver_user_id, :amount, :payment_method, :status, :metadata)'
        );
        $stmt->execute([
            'id' => $id,
            'sender_user_id' => $payment->getSenderUserId(),
            'receiver_user_id' => $payment->getReceiverUserId(),
            'amount' => $payment->getAmount(),
            'payment_method' => $payment->getPaymentMethod(),
            'status' => $payment->getStatus(),
            'metadata' => $payment->getMetadata() ? json_encode($payment->getMetadata()) : null
        ]);
        
        return new Payment(
            $payment->getSenderUserId(),
            $payment->getReceiverUserId(),
            $payment->getAmount(),
            $payment->getPaymentMethod(),
            $payment->getStatus(),
            $payment->getMetadata(),
            $payment->getCreatedAt(),
            $id
        );
    }

    public function update(Payment $payment): bool
    {
        $stmt = $this->pdo->prepare('UPDATE payments SET status = :status WHERE id = :id');
        return $stmt->execute([
            'status' => $payment->getStatus(),
            'id' => $payment->getId()
        ]);
    }
}
