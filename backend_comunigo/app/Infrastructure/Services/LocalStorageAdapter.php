<?php

namespace App\Infrastructure\Services;

use App\Domain\Repositories\StorageRepositoryInterface;

class LocalStorageAdapter implements StorageRepositoryInterface
{
    private string $uploadDir;
    private string $publicUrl;

    public function __construct(string $uploadDir, string $publicUrl)
    {
        $this->uploadDir = rtrim($uploadDir, '/') . '/';
        $this->publicUrl = rtrim($publicUrl, '/') . '/';
        
        if (!is_dir($this->uploadDir)) {
            mkdir($this->uploadDir, 0755, true);
        }
    }

    public function store(string $tempPath, string $filename): string
    {
        $targetPath = $this->uploadDir . $filename;
        
        if (!rename($tempPath, $targetPath)) {
            throw new \Exception("Failed to move uploaded file");
        }
        
        return $this->publicUrl . $filename;
    }
}
