package com.foro.hub.controller;


import com.foro.hub.domain.ValidacionException;
import com.foro.hub.domain.topico.*;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/topicos")
@SecurityRequirement(name = "bearer-key")
public class TopicoController {

    @Autowired
    private TopicoRepository topicoRepository;

    @PostMapping
    public ResponseEntity<DatosRespuestaTopico> registrarTopico(@RequestBody @Valid DatosRegistroTopico datosRegistroTopico){
        if(topicoRepository.existsByTituloAndMensaje(datosRegistroTopico.titulo(), datosRegistroTopico.mensaje())){
            throw new ValidacionException("El titulo y el mensaje ya existen!");
        }
        Topico topico = topicoRepository.save(new Topico(datosRegistroTopico));

        DatosRespuestaTopico respuesta = new DatosRespuestaTopico(
                topico.getId(),
                topico.getTitulo(),
                topico.getMensaje(),
                topico.getFechaDeCreacion(),
                topico.getAutor(),
                topico.getCurso()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
    }

    @GetMapping
    public ResponseEntity<Page<DatosListadoTopico>> listadoTopicos(@PageableDefault(size=2)Pageable paginacion) {
        return ResponseEntity.ok(topicoRepository.findByStatusTrue(paginacion).map(DatosListadoTopico::new));
    }

    @GetMapping("/{id}")
    public ResponseEntity<DatosRespuestaTopico> obtenerTopico(@PathVariable Long id) {
        if(!topicoRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Topico no existe");
        }

        var topico = topicoRepository.getReferenceById(id);

        var datosRespuesta = new DatosRespuestaTopico(
                topico.getId(),
                topico.getTitulo(),
                topico.getMensaje(),
                topico.getFechaDeCreacion(),
                topico.getAutor(),
                topico.getCurso()
        );

        return ResponseEntity.ok(datosRespuesta);
    }

    @PutMapping("/{id}")
    @Transactional
    public ResponseEntity actualizarTopico(@RequestBody @Valid DatosActualizarTopico datosActualizarTopico) {
        if(!topicoRepository.existsById(datosActualizarTopico.id())){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Topico no existe");
        }
        Topico topico =topicoRepository.getReferenceById(datosActualizarTopico.id());
        topico.actualizarTopico(datosActualizarTopico);

        var datosRespuesta = new DatosRespuestaTopico(
                topico.getId(),
                topico.getTitulo(),
                topico.getMensaje(),
                topico.getFechaDeCreacion(),
                topico.getAutor(),
                topico.getCurso()
        );

        return ResponseEntity.ok(datosRespuesta);
    }

    //DELETE LOGICO
    @DeleteMapping("/{id}")
    @Transactional
    public ResponseEntity desactivarTopico(@PathVariable Long id) {
        if(!topicoRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Topico no existe");
        }
        Topico topico = topicoRepository.getReferenceById(id);
        topico.desactivarTopico();
        return ResponseEntity.noContent().build();
    }

    //DELETE
    @DeleteMapping("/eliminar/{id}")
    @Transactional
    public ResponseEntity eliminarTopico(@PathVariable Long id) {
        if(!topicoRepository.existsById(id)){
            throw new ResponseStatusException(HttpStatus.NOT_FOUND,"Topico no existe");
        }

        topicoRepository.deleteById(id);

        // Retornar 204 No Content
        return ResponseEntity.ok("Tópico eliminado correctamente");
    }
}
