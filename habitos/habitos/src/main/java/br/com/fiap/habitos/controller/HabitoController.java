package br.com.fiap.habitos.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import br.com.fiap.habitos.model.Habito;
import br.com.fiap.habitos.model.HabitoRequest;
import br.com.fiap.habitos.service.HabitoService;
import jakarta.validation.Valid;

@RestController // controller REST: o retorno dos métodos vira JSON no corpo da resposta
@RequestMapping("/api/habitos") // prefixo comum a todos os endpoints, declarado uma vez só
public class HabitoController {

    private final HabitoService habitoService;

    // Injeção por construtor: com um único construtor o Spring injeta sem precisar de @Autowired
    public HabitoController(HabitoService habitoService) {
        this.habitoService = habitoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED) // 201: hábito criado
    public Habito salvar(@Valid @RequestBody HabitoRequest request) { // @Valid: dados inválidos viram 400 antes de chegar no service
        return habitoService.salvar(request);
    }

    // Sem @ResponseStatus: 200 OK já é o padrão quando o método retorna normalmente
    @GetMapping
    public List<Habito> listarTodos() {
        return habitoService.listarTodos();
    }

    @GetMapping("/{id}")
    public Habito buscarPorId(@PathVariable Long id) { // @PathVariable: o id vem da URL
        return habitoService.buscarPorId(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT) // 204: excluído com sucesso, sem corpo na resposta
    public void excluir(@PathVariable Long id) {
        habitoService.excluir(id);
    }

    @PutMapping("/{id}")
    public Habito atualizar(@PathVariable Long id, @Valid @RequestBody HabitoRequest request) { // o id da URL decide qual hábito é alterado
        return habitoService.atualizar(id, request);
    }
}
