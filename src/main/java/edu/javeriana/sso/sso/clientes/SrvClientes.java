package edu.javeriana.sso.sso.clientes;

import edu.javeriana.sso.sso.seguridad.Claims;
import java.util.Objects;
import org.springframework.stereotype.Service;

@Service
public class SrvClientes {
    private final RepoClientes repo;

    public SrvClientes(RepoClientes repo) {
        this.repo = repo;
    }

    /** Crea o actualiza el contacto si cambió algo. */
    public void asegurar(Claims c) {
        ClienteContacto actual = repo.findById(c.cedula()).orElse(null);
        if (actual == null || !Objects.equals(actual.getCorreo(), c.correo())
                || !Objects.equals(actual.getCelular(), c.celular())
                || !Objects.equals(actual.getDireccion(), c.direccion())
                || !Objects.equals(actual.getNombre(), c.nombre())) {
            repo.save(new ClienteContacto(c.cedula(), c.nombre(), c.correo(), c.celular(), c.direccion()));
        }
    }
}
