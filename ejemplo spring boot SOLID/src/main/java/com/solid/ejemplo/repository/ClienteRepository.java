package com.solid.ejemplo.repository;

import com.solid.ejemplo.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Repositorio Spring Data JPA para la entidad 'Cliente'.
 *
 * Principios SOLID aplicados:
 * - Single Responsibility Principle (SRP): Responsable exclusivamente del acceso,
 *   persistencia y consultas a la base de datos para la entidad Cliente.
 * - Interface Segregation Principle (ISP): Spring Data segrega las operaciones CRUD
 *   y paginación en interfaces reutilizables y desacopladas (JpaRepository, CrudRepository).
 * - Dependency Inversion Principle (DIP): Los servicios dependerán de esta interfaz abstracta,
 *   no de una implementación concreta ni de JDBC directamente.
 */
@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    /**
     * Verifica si existe un cliente registrado con el correo electrónico especificado.
     * Spring Data JPA deriva automáticamente la consulta SQL a partir del nombre del método.
     *
     * @param email Correo electrónico a verificar.
     * @return true si ya existe un cliente con ese email, false en caso contrario.
     */
    boolean existsByEmail(String email);

    /**
     * Busca un cliente a partir de su correo electrónico.
     *
     * @param email Correo electrónico del cliente.
     * @return Optional con el Cliente si fue encontrado, o vacío si no existe.
     */
    Optional<Cliente> findByEmail(String email);
}
