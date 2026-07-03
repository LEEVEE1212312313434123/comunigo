<?php

namespace App\Domain\Repositories;

interface StorageRepositoryInterface
{
    /**
     * Guarda un archivo en el almacenamiento.
     * 
     * @param string $tempPath Ruta temporal del archivo
     * @param string $filename Nombre final deseado
     * @return string URL pública del archivo guardado
     */
    public function store(string $tempPath, string $filename): string;
}
