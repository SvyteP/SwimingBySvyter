-- MySQL Workbench Forward Engineering

SET @OLD_UNIQUE_CHECKS=@@UNIQUE_CHECKS, UNIQUE_CHECKS=0;
SET @OLD_FOREIGN_KEY_CHECKS=@@FOREIGN_KEY_CHECKS, FOREIGN_KEY_CHECKS=0;
SET @OLD_SQL_MODE=@@SQL_MODE, SQL_MODE='ONLY_FULL_GROUP_BY,STRICT_TRANS_TABLES,NO_ZERO_IN_DATE,NO_ZERO_DATE,ERROR_FOR_DIVISION_BY_ZERO,NO_ENGINE_SUBSTITUTION';

-- -----------------------------------------------------
-- Schema mydb
-- -----------------------------------------------------
-- -----------------------------------------------------
-- Schema swim
-- -----------------------------------------------------

-- -----------------------------------------------------
-- Schema swim
-- -----------------------------------------------------
CREATE SCHEMA IF NOT EXISTS `swim` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci ;
USE `swim` ;

-- -----------------------------------------------------
-- Table `swim`.`categories`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`categories` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 2
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`complexity`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`complexity` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 8
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`questioner`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`questioner` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `age` INT NULL DEFAULT NULL,
  `count_train_one_week` INT NULL DEFAULT NULL,
  `count_week` INT NULL DEFAULT NULL,
  `gender` VARCHAR(255) NULL DEFAULT NULL,
  `time_train` INT NULL DEFAULT NULL,
  `length_pool` INT NULL DEFAULT NULL,
  `complexity_id` BIGINT NULL DEFAULT NULL,
  `level_train` VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `FKnlvoe9aiivja7nas8rxgtbhjo` (`complexity_id` ASC) VISIBLE,
  CONSTRAINT `FKnlvoe9aiivja7nas8rxgtbhjo`
    FOREIGN KEY (`complexity_id`)
    REFERENCES `swim`.`complexity` (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 47
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`customers`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`customers` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `email` VARCHAR(255) NOT NULL,
  `name` VARCHAR(255) NOT NULL,
  `password` VARCHAR(255) NOT NULL,
  `questioner_id` BIGINT NULL DEFAULT NULL,
  `categories_id` BIGINT NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_customers_questioner1_idx` (`questioner_id` ASC) VISIBLE,
  INDEX `fk_customers_categories1_idx` (`categories_id` ASC) VISIBLE,
  CONSTRAINT `fk_customers_categories1`
    FOREIGN KEY (`categories_id`)
    REFERENCES `swim`.`categories` (`id`),
  CONSTRAINT `fk_customers_questioner1`
    FOREIGN KEY (`questioner_id`)
    REFERENCES `swim`.`questioner` (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 59
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`inventory`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`inventory` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NULL DEFAULT NULL,
  PRIMARY KEY (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 11
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`customers_has_inventory`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`customers_has_inventory` (
  `customers_id` BIGINT NOT NULL,
  `inventory_id` BIGINT NOT NULL,
  PRIMARY KEY (`customers_id`, `inventory_id`),
  INDEX `fk_customers_has_inventory_inventory1_idx` (`inventory_id` ASC) VISIBLE,
  INDEX `fk_customers_has_inventory_customers1_idx` (`customers_id` ASC) VISIBLE,
  CONSTRAINT `fk_customers_has_inventory_customers1`
    FOREIGN KEY (`customers_id`)
    REFERENCES `swim`.`customers` (`id`),
  CONSTRAINT `fk_customers_has_inventory_inventory1`
    FOREIGN KEY (`inventory_id`)
    REFERENCES `swim`.`inventory` (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`trainings`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`trainings` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `name` VARCHAR(255) NULL DEFAULT NULL,
  `hitch` VARCHAR(255) NULL DEFAULT NULL,
  `main_training` VARCHAR(255) NULL DEFAULT NULL,
  `warm_up` VARCHAR(255) NULL DEFAULT NULL,
  `complexity_id` BIGINT NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `FK513ds5so1yqqct0ohp5aq6ake` (`complexity_id` ASC) VISIBLE,
  CONSTRAINT `FK513ds5so1yqqct0ohp5aq6ake`
    FOREIGN KEY (`complexity_id`)
    REFERENCES `swim`.`complexity` (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 19
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`user_trainings`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`user_trainings` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `customers_id` BIGINT NOT NULL,
  `trainings_id` BIGINT NOT NULL,
  `completed` BIT(1) NULL DEFAULT NULL,
  `like_train` BIT(1) NULL DEFAULT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_user_list_trainings_trainings1_idx` (`trainings_id` ASC) VISIBLE,
  INDEX `fk_user_trainings_customers1_idx` (`customers_id` ASC) VISIBLE,
  CONSTRAINT `fk_user_list_trainings_trainings1`
    FOREIGN KEY (`trainings_id`)
    REFERENCES `swim`.`trainings` (`id`),
  CONSTRAINT `fk_user_trainings_customers1`
    FOREIGN KEY (`customers_id`)
    REFERENCES `swim`.`customers` (`id`))
ENGINE = InnoDB
AUTO_INCREMENT = 1016
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`result`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`result` (
  `id` BIGINT NOT NULL AUTO_INCREMENT,
  `m100` VARCHAR(255) NULL DEFAULT NULL,
  `m200` VARCHAR(255) NULL DEFAULT NULL,
  `m50` VARCHAR(255) NULL DEFAULT NULL,
  `main_exer` VARCHAR(255) NULL DEFAULT NULL,
  `user_trainings_id` BIGINT NOT NULL,
  PRIMARY KEY (`id`),
  INDEX `fk_result_user_trainings1_idx` (`user_trainings_id` ASC) VISIBLE,
  CONSTRAINT `FK5wkt3u57frkj0tssb891k21sg`
    FOREIGN KEY (`user_trainings_id`)
    REFERENCES `swim`.`user_trainings` (`id`),
  CONSTRAINT `fk_result_user_trainings1`
    FOREIGN KEY (`id`)
    REFERENCES `swim`.`user_trainings` (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


-- -----------------------------------------------------
-- Table `swim`.`trainings_has_inventory`
-- -----------------------------------------------------
CREATE TABLE IF NOT EXISTS `swim`.`trainings_has_inventory` (
  `trainings_id` BIGINT NOT NULL,
  `inventory_id` BIGINT NOT NULL,
  PRIMARY KEY (`trainings_id`, `inventory_id`),
  INDEX `fk_trainings_has_inventory_inventory1_idx` (`inventory_id` ASC) VISIBLE,
  INDEX `fk_trainings_has_inventory_trainings1_idx` (`trainings_id` ASC) VISIBLE,
  CONSTRAINT `fk_trainings_has_inventory_inventory1`
    FOREIGN KEY (`inventory_id`)
    REFERENCES `swim`.`inventory` (`id`),
  CONSTRAINT `fk_trainings_has_inventory_trainings1`
    FOREIGN KEY (`trainings_id`)
    REFERENCES `swim`.`trainings` (`id`))
ENGINE = InnoDB
DEFAULT CHARACTER SET = utf8mb4
COLLATE = utf8mb4_0900_ai_ci;


SET SQL_MODE=@OLD_SQL_MODE;
SET FOREIGN_KEY_CHECKS=@OLD_FOREIGN_KEY_CHECKS;
SET UNIQUE_CHECKS=@OLD_UNIQUE_CHECKS;
