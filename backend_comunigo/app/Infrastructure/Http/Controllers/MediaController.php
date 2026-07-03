<?php

namespace App\Infrastructure\Http\Controllers;

use Psr\Http\Message\ResponseInterface as Response;
use Psr\Http\Message\ServerRequestInterface as Request;
use App\Application\Media\UploadImage;

class MediaController
{
    private UploadImage $uploadImage;

    public function __construct(UploadImage $uploadImage)
    {
        $this->uploadImage = $uploadImage;
    }

    public function upload(Request $request, Response $response): Response
    {
        $userId = $request->getAttribute('user_id');
        
        $uploadedFiles = $request->getUploadedFiles();
        if (empty($uploadedFiles['image']) && empty($uploadedFiles['file'])) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'code' => 'VALIDATION_ERROR',
                'message' => 'No image uploaded'
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(422);
        }

        $imageFile = $uploadedFiles['file'] ?? $uploadedFiles['image'];
        if ($imageFile->getError() !== UPLOAD_ERR_OK) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'code' => 'UPLOAD_ERROR',
                'message' => 'Error uploading image'
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(422);
        }

        $tempFilePath = $imageFile->getFilePath(); // Or handle stream directly depending on Slim config
        if (!$tempFilePath) {
             // Fallback for Slim uploaded files if getFilePath isn't available
             $tempFilePath = tempnam(sys_get_temp_dir(), 'upl');
             $imageFile->moveTo($tempFilePath);
        }

        try {
            $url = $this->uploadImage->execute($userId, $tempFilePath, $imageFile->getClientFilename());
            $response->getBody()->write(json_encode([
                'status' => 'success',
                'message' => 'Imagen de perfil actualizada con éxito',
                'data' => [
                    'profile_image_url' => $url
                ]
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(200);
        } catch (\Exception $e) {
            $response->getBody()->write(json_encode([
                'status' => 'error',
                'code' => 'SERVER_ERROR',
                'message' => $e->getMessage()
            ]));
            return $response->withHeader('Content-Type', 'application/json')->withStatus(500);
        }
    }
}
