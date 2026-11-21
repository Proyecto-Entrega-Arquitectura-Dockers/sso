package edu.javeriana.sso.sso.clientes;

import org.springframework.data.jpa.repository.JpaRepository;

public interface RepoClientes extends JpaRepository<ClienteContacto, String> {
}
