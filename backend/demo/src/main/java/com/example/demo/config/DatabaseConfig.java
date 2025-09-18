package com.example.demo.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.modules.reserva.entity.EstadoReserva;
import com.example.demo.modules.reserva.repository.EstadoReservaRepository;
import com.example.demo.modules.administrador.entity.Administrador;
import com.example.demo.modules.administrador.entity.Rol;
import com.example.demo.modules.administrador.repository.AdministradorRepository;
import com.example.demo.modules.cancha.entity.TipoCancha;
import com.example.demo.modules.cancha.repository.TipoCanchaRepository;
import com.example.demo.modules.reserva.entity.Horario;
import com.example.demo.modules.reserva.entity.DiaSemana;
import com.example.demo.modules.reserva.repository.HorarioRepository;
import com.example.demo.modules.reserva.entity.Tarifa;
import com.example.demo.modules.reserva.repository.TarifaRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.List;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class DatabaseConfig {

    private final EstadoReservaRepository estadoReservaRepository;
    private final AdministradorRepository administradorRepository;
    private final TipoCanchaRepository tipoCanchaRepository;
    private final HorarioRepository horarioRepository;
    private final TarifaRepository tarifaRepository;

    @Bean
    @Transactional
    public CommandLineRunner initDatabase() {
        return args -> {
            log.info("Inicializando base de datos con datos básicos...");
            
            // Crear estados de reserva
            createEstadosReserva();
            
            // Crear administrador por defecto
            createAdministradorDefault();
            
            // Crear tipos de cancha
            createTiposCancha();
            
            // Crear horarios
            createHorarios();
            
            // Crear tarifas
            createTarifas();
            
            log.info("Base de datos inicializada exitosamente");
        };
    }

    private void createEstadosReserva() {
        if (estadoReservaRepository.count() == 0) {
            log.info("Creando estados de reserva...");
            
            estadoReservaRepository.save(EstadoReserva.builder()
                    .nombre("PENDIENTE")
                    .descripcion("Reserva pendiente de confirmación")
                    .build());
            
            estadoReservaRepository.save(EstadoReserva.builder()
                    .nombre("CONFIRMADA")
                    .descripcion("Reserva confirmada")
                    .build());
            
            estadoReservaRepository.save(EstadoReserva.builder()
                    .nombre("CANCELADA")
                    .descripcion("Reserva cancelada")
                    .build());
            
            estadoReservaRepository.save(EstadoReserva.builder()
                    .nombre("COMPLETADA")
                    .descripcion("Reserva completada")
                    .build());
        }
    }

    private void createAdministradorDefault() {
        if (administradorRepository.count() == 0) {
            log.info("Creando administrador por defecto...");
            
            administradorRepository.save(Administrador.builder()
                    .usuario("admin")
                    .password("$2a$10$92IXUNpkjO0rOQ5byMi.Ye4oKoEa3Ro9llC/.og/at2.uheWG/igi") // password
                    .nombre("Administrador")
                    .email("admin@canchas.com")
                    .rol(Rol.SUPER_ADMIN)
                    .build());
        }
    }

    private void createTiposCancha() {
        if (tipoCanchaRepository.count() == 0) {
            log.info("Creando tipos de cancha...");
            
            tipoCanchaRepository.save(TipoCancha.builder()
                    .nombre("Fútbol")
                    .descripcion("Cancha de fútbol 11")
                    .capacidadMaxima(22)
                    .build());
            
            tipoCanchaRepository.save(TipoCancha.builder()
                    .nombre("Fútbol 7")
                    .descripcion("Cancha de fútbol 7")
                    .capacidadMaxima(14)
                    .build());
            
            tipoCanchaRepository.save(TipoCancha.builder()
                    .nombre("Básquet")
                    .descripcion("Cancha de básquetbol")
                    .capacidadMaxima(10)
                    .build());
            
            tipoCanchaRepository.save(TipoCancha.builder()
                    .nombre("Tenis")
                    .descripcion("Cancha de tenis")
                    .capacidadMaxima(4)
                    .build());
        }
    }

    private void createHorarios() {
        if (horarioRepository.count() == 0) {
            log.info("Creando horarios...");
            
            // Horarios para todos los días de la semana
            for (DiaSemana dia : DiaSemana.values()) {
                // Mañana: 6:00 - 12:00
                horarioRepository.save(Horario.builder()
                        .horaInicio(LocalTime.of(6, 0))
                        .horaFin(LocalTime.of(12, 0))
                        .diaSemana(dia)
                        .disponible(true)
                        .build());
                
                // Tarde: 12:00 - 18:00
                horarioRepository.save(Horario.builder()
                        .horaInicio(LocalTime.of(12, 0))
                        .horaFin(LocalTime.of(18, 0))
                        .diaSemana(dia)
                        .disponible(true)
                        .build());
                
                // Noche: 18:00 - 22:00
                horarioRepository.save(Horario.builder()
                        .horaInicio(LocalTime.of(18, 0))
                        .horaFin(LocalTime.of(22, 0))
                        .diaSemana(dia)
                        .disponible(true)
                        .build());
            }
        }
    }

    private void createTarifas() {
        if (tarifaRepository.count() == 0) {
            log.info("Creando tarifas...");
            
            // Obtener tipos de cancha y horarios
            List<TipoCancha> tiposCancha = tipoCanchaRepository.findAll();
            List<Horario> horarios = horarioRepository.findAll();
            
            // Crear tarifas para cada combinación de tipo de cancha y horario
            for (TipoCancha tipoCancha : tiposCancha) {
                for (Horario horario : horarios) {
                    BigDecimal precio = calcularPrecio(tipoCancha.getNombre(), horario.getDiaSemana());
                    
                    tarifaRepository.save(Tarifa.builder()
                            .precio(precio)
                            .descuento(BigDecimal.ZERO)
                            .tipoCancha(tipoCancha)
                            .horario(horario)
                            .build());
                }
            }
        }
    }

    private BigDecimal calcularPrecio(String tipoCancha, DiaSemana diaSemana) {
        BigDecimal precioBase = switch (tipoCancha) {
            case "Fútbol" -> new BigDecimal("50000");
            case "Fútbol 7" -> new BigDecimal("40000");
            case "Básquet" -> new BigDecimal("35000");
            case "Tenis" -> new BigDecimal("30000");
            default -> new BigDecimal("25000");
        };
        
        // Aplicar recargo para fines de semana
        if (diaSemana == DiaSemana.SABADO || diaSemana == DiaSemana.DOMINGO) {
            precioBase = precioBase.multiply(new BigDecimal("1.2")); // 20% de recargo
        }
        
        return precioBase;
    }
}
