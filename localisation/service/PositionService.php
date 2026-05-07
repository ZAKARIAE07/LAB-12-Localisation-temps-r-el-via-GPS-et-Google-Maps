<?php
include_once __DIR__ . '/../dao/IDao.php';
include_once __DIR__ . '/../classe/Position.php';
include_once __DIR__ . '/../connexion/Connexion.php';

class PositionService implements IDao {
    private $connexion;

    public function __construct() {
        $this->connexion = new Connexion();
    }

    public function create($position) {
        // Syntaxe SQL blindée pour MariaDB
        $sql = "INSERT INTO `position` (`latitude`, `longitude`, `date`, `imei`) VALUES (?, ?, ?, ?)";
        try {
            $stmt = $this->connexion->getConnextion()->prepare($sql);
            $stmt->execute([
                $position->getLatitude(),
                $position->getLongitude(),
                $position->getDate(),
                $position->getImei()
            ]);
            return true;
        } catch (PDOException $e) {
            error_log("Erreur SQL Create: " . $e->getMessage());
            throw $e;
        }
    }

    public function getAll() {
        try {
            // Utilisation des backticks pour éviter les conflits
            $query = "SELECT * FROM `position` ORDER BY `date` DESC";
            $req = $this->connexion->getConnextion()->prepare($query);
            $req->execute();
            return $req->fetchAll(PDO::FETCH_ASSOC);
        } catch (PDOException $e) {
            error_log("Erreur SQL GetAll: " . $e->getMessage());
            return [];
        }
    }

    public function update($obj) {}
    public function delete($obj) {}
    public function getById($obj) {}
}
