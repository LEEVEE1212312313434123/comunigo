<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Payments\ProcessPayment;
use App\Application\Payments\ListPayments;

class PaymentController
{
    private ProcessPayment $processPayment;
    private ListPayments $listPayments;

    public function __construct(ProcessPayment $processPayment, ListPayments $listPayments)
    {
        $this->processPayment = $processPayment;
        $this->listPayments = $listPayments;
    }

    public function process(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        $data = json_decode((string)$request->getBody(), true);
        
        $targetUserId = $data['target_user_id'] ?? $data['receiver_user_id'] ?? '';
        $amount = $data['amount'] ?? 0.0;
        $currency = $data['currency'] ?? 'PEN'; // Moneda por defecto
        $method = $data['payment_method'] ?? 'qr';
        $direction = $data['direction'] ?? 'pay'; // 'pay' or 'charge'

        if (empty($targetUserId) || $amount <= 0) {
            $response->getBody()->write(json_encode(['error' => 'Invalid payment data']));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }

        if ($direction === 'charge') {
            $senderId = $targetUserId;
            $receiverId = $userId;
        } else {
            $senderId = $userId;
            $receiverId = $targetUserId;
        }

        try {
            $payment = $this->processPayment->execute($senderId, $receiverId, (float)$amount, $currency, $method);
            $response->getBody()->write(json_encode([
                'message' => 'Payment processed',
                'status' => $payment->getStatus(),
                'payment_id' => $payment->getId()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }

    public function listPayments(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        
        try {
            $payments = $this->listPayments->execute($userId);
            $response->getBody()->write(json_encode($payments));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(500);
        }
    }
}
