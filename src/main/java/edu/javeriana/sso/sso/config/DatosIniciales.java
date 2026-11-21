package edu.javeriana.sso.sso.config;

import edu.javeriana.sso.sso.bienes.Bien;
import edu.javeriana.sso.sso.bienes.RepoBienes;
import edu.javeriana.sso.sso.subastas.RepoSubastas;
import edu.javeriana.sso.sso.subastas.Subasta;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.Instant;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Bienes y subastas de demostración (solo si la tabla de bienes está vacía). Arranca las instancias de a una. */
@Configuration
public class DatosIniciales {
    private static final Logger log = LoggerFactory.getLogger(DatosIniciales.class);

    @Bean
    CommandLineRunner datosDemo(RepoBienes bienes, RepoSubastas subastas, @Value("${sso.demo.cargar-datos}") boolean cargar) {
        return args -> {
            if (!cargar || bienes.count() > 0) return;
            Bien b1 = bienes.save(new Bien("Camioneta Toyota Prado 2018", "Incautada, buen estado", "VEHICULOS", new BigDecimal("90000000")));
            Bien b2 = bienes.save(new Bien("Apartamento 2 alcobas, Chapinero", "Incautado, 65 m²", "INMUEBLES", new BigDecimal("250000000")));
            Bien b3 = bienes.save(new Bien("Reloj Rolex Datejust", "Incautado, con certificado", "JOYAS", new BigDecimal("15000000")));
            Bien b4 = bienes.save(new Bien("Lote de 10 portátiles", "Incautados, nuevos", "TECNOLOGIA", new BigDecimal("12000000")));
            Instant ahora = Instant.now();
            subastas.save(new Subasta(b1.getId(), ahora.minusSeconds(60), ahora.plus(Duration.ofMinutes(3))));   // cierra pronto: para la demo
            subastas.save(new Subasta(b2.getId(), ahora.minusSeconds(60), ahora.plus(Duration.ofHours(2))));
            subastas.save(new Subasta(b3.getId(), ahora.minusSeconds(60), ahora.plus(Duration.ofDays(1))));
            log.info("Datos de demostración cargados (4 bienes, 3 subastas; {} sin subasta)", b4.getNombre());
        };
    }
}
