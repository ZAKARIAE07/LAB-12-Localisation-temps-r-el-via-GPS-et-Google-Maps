<?php
class Connexion {
    private $connextion;

    public function __construct() {
        $host = 'localhost';
        $dbname = 'localisation';
        $login = 'root';
        $password = ''; // Par défaut vide sur XAMPP

        try {
            $dsn = "mysql:host=$host;dbname=$dbname;charset=utf8";
            $this->connextion = new PDO($dsn, $login, $password);
            // Activer les erreurs SQL
            $this->connextion->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
        } catch (Exception $e) {
            // Si ça plante, on affiche l'erreur au lieu d'une page vide
            header('Content-Type: application/json');
            die(json_encode([
                "ok" => false,
                "error" => "Connexion DB impossible : " . $e->getMessage()
            ]));
        }
    }

    function getConnextion() {
        return $this->connextion;
    }
}
