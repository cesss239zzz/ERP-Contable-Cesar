package com.victorgym.sistemacontable.service;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.victorgym.sistemacontable.model.*;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Capa de persistencia basada en archivos JSON.
 * Para volver a usar JPA/SQL Server, reemplaza las implementaciones de los
 * servicios (*ServiceImpl) y restaura las dependencias en pom.xml.
 */
@Service
public class ArchivoService {

    private static final Logger log = LoggerFactory.getLogger(ArchivoService.class);

    private static final String ARCHIVO_USUARIOS  = "usuarios.json";
    private static final String ARCHIVO_EMPRESAS  = "empresas.json";
    private static final String ARCHIVO_CUENTAS   = "cuentas.json";
    private static final String ARCHIVO_ASIENTOS  = "asientos.json";

    private final ObjectMapper mapper;
    private final Path dataDir;

    public ArchivoService(@Value("${app.data.dir:data}") String dataDirPath) {
        this.dataDir = Paths.get(dataDirPath);
        this.mapper = new ObjectMapper();
        this.mapper.registerModule(new JavaTimeModule());
        this.mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        this.mapper.enable(SerializationFeature.INDENT_OUTPUT);
        this.mapper.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    @PostConstruct
    public void init() throws IOException {
        Files.createDirectories(dataDir);
        log.info("Persistencia en archivos activa. Directorio: {}", dataDir.toAbsolutePath());
    }

    // ── Usuarios ──────────────────────────────────────────────────────────────

    public List<Usuario> leerUsuarios() {
        return leer(ARCHIVO_USUARIOS, Usuario.class);
    }

    public void guardarUsuarios(List<Usuario> lista) {
        guardar(ARCHIVO_USUARIOS, lista);
    }

    // ── Empresas ──────────────────────────────────────────────────────────────

    public List<Empresa> leerEmpresas() {
        return leer(ARCHIVO_EMPRESAS, Empresa.class);
    }

    public void guardarEmpresas(List<Empresa> lista) {
        guardar(ARCHIVO_EMPRESAS, lista);
    }

    // ── Cuentas ───────────────────────────────────────────────────────────────

    public List<Cuenta> leerCuentas() {
        return leer(ARCHIVO_CUENTAS, Cuenta.class);
    }

    public void guardarCuentas(List<Cuenta> lista) {
        guardar(ARCHIVO_CUENTAS, lista);
    }

    // ── Asientos ──────────────────────────────────────────────────────────────

    public List<AsientoContable> leerAsientos() {
        return leer(ARCHIVO_ASIENTOS, AsientoContable.class);
    }

    public void guardarAsientos(List<AsientoContable> lista) {
        guardar(ARCHIVO_ASIENTOS, lista);
    }

    // ── Generador de ID ───────────────────────────────────────────────────────

    public static <T> Long nextId(List<T> lista, Function<T, Long> idExtractor) {
        return lista.stream()
                .map(idExtractor)
                .filter(id -> id != null)
                .max(Long::compareTo)
                .map(max -> max + 1)
                .orElse(1L);
    }

    // ── I/O genérico ──────────────────────────────────────────────────────────

    private <T> List<T> leer(String archivo, Class<T> tipo) {
        Path ruta = dataDir.resolve(archivo);
        if (!Files.exists(ruta)) return new ArrayList<>();
        try {
            return mapper.readValue(
                    ruta.toFile(),
                    mapper.getTypeFactory().constructCollectionType(List.class, tipo));
        } catch (IOException e) {
            log.error("Error leyendo {}: {}", archivo, e.getMessage());
            return new ArrayList<>();
        }
    }

    private <T> void guardar(String archivo, List<T> lista) {
        Path ruta = dataDir.resolve(archivo);
        try {
            mapper.writeValue(ruta.toFile(), lista);
        } catch (IOException e) {
            throw new RuntimeException("Error guardando " + archivo + ": " + e.getMessage(), e);
        }
    }
}