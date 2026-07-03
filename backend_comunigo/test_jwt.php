<?php
require __DIR__ . '/vendor/autoload.php';
use Firebase\JWT\JWT;
use Firebase\JWT\Key;

$token = 'eyJ0eXAiOiJKV1QiLCJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZW1haWwiOiJ0aXRhbmRleW1heEBnbWFpbC5jb20iLCJpYXQiOjE3ODI4NzYwMTcsImV4cCI6MTc4MzQ4MDgxN30.aEUbOJGFqgBRwmQJJEL46Gbpyxy5QX1yVOx92dO9YF0';
$secret = 'comunigO_123*';

try {
    $decoded = JWT::decode($token, new Key($secret, 'HS256'));
    echo "Decoded OK!\n";
    print_r($decoded);
} catch (\Exception $e) {
    echo "Error: " . $e->getMessage() . "\n";
}
