<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Auth\LoginUser;
use App\Application\Auth\RegisterUser;
use App\Domain\Repositories\UserRepositoryInterface;
use Firebase\JWT\JWT;
use GuzzleHttp\Client;

class AuthController
{
    private LoginUser $loginUser;
    private RegisterUser $registerUser;
    private string $jwtSecret;
    private ?UserRepositoryInterface $userRepository;

    public function __construct(LoginUser $loginUser, RegisterUser $registerUser, string $jwtSecret, ?UserRepositoryInterface $userRepository = null)
    {
        $this->loginUser = $loginUser;
        $this->registerUser = $registerUser;
        $this->jwtSecret = $jwtSecret;
        $this->userRepository = $userRepository;
    }

    public function login(Request $request, Response $response): Response
    {
        $data = json_decode((string)$request->getBody(), true);
        $email = $data['email'] ?? '';
        $password = $data['password'] ?? '';

        $userData = $this->loginUser->execute($email, $password);

        if ($userData) {
            $payload = [
                'sub' => $userData['sub'] ?? $userData['user_id'], // Ensure sub is filled
                'email' => $userData['email'],
                'iat' => time(),
                'exp' => time() + (60 * 60 * 24 * 7) // 1 week
            ];
            $token = JWT::encode($payload, $this->jwtSecret, 'HS256');

            $response->getBody()->write(json_encode(['token' => $token, 'user' => $userData]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        }

        $response->getBody()->write(json_encode(['error' => 'Invalid credentials']));
        return $response->withHeader('Content-Type', 'application/json')->withStatus(401);
    }

    public function register(Request $request, Response $response): Response
    {
        $data = json_decode((string)$request->getBody(), true);
        $name = $data['name'] ?? '';
        $email = $data['email'] ?? '';
        $password = $data['password'] ?? '';
        $phone = $data['phone'] ?? ''; // <--- Capture phone

        try {
            $user = $this->registerUser->execute($name, $email, $password, $phone);
            $response->getBody()->write(json_encode(['message' => 'User registered', 'user_id' => $user->getId()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(201);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode(['error' => $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }
    }

    public function loginWithGoogle(Request $request, Response $response): Response
    {
        $data = json_decode((string)$request->getBody(), true);
        $idToken = $data['id_token'] ?? '';

        if (empty($idToken)) {
            $response->getBody()->write(json_encode(['error' => 'Missing ID token']));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(400);
        }

        try {
            // Verify Google ID Token
            $client = new Client(['verify' => false]);
            $res = $client->get("https://oauth2.googleapis.com/tokeninfo?id_token=" . $idToken);
            $payload = json_decode((string)$res->getBody(), true);

            $email = $payload['email'] ?? null;
            $name = $payload['name'] ?? 'Usuario Google';

            if (!$email) {
                throw new \Exception("Invalid token payload: Email missing");
            }

            // Check if user exists
            $user = $this->userRepository->findByEmail($email);

            if (!$user) {
                // Auto register
                $randomPassword = bin2hex(random_bytes(16));
                $user = $this->registerUser->execute($name, $email, $randomPassword, "000000000");
            }

            // Generate JWT Token
            $jwtPayload = [
                'sub' => $user->getId(),
                'email' => $user->getEmail(),
                'iat' => time(),
                'exp' => time() + (60 * 60 * 24 * 7) // 1 week
            ];
            $token = JWT::encode($jwtPayload, $this->jwtSecret, 'HS256');

            // Format User Data for Response
            $userData = [
                'user_id' => $user->getId(),
                'sub' => $user->getId(),
                'email' => $user->getEmail(),
                'name' => $user->getName(),
                'phone' => $user->getPhone(),
                'language' => $user->getLanguage(),
                'firebase_token' => $user->getFirebaseToken()
            ];

            $response->getBody()->write(json_encode(['token' => $token, 'user' => $userData]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);

        } catch (\Exception $e) {
            file_put_contents(__DIR__ . '/../../../../logs/google_auth_error.log', date('Y-m-d H:i:s') . " - " . $e->getMessage() . "\n", FILE_APPEND);
            $response->getBody()->write(json_encode(['error' => 'Invalid Google Token: ' . $e->getMessage()]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(401);
        }
    }
}
