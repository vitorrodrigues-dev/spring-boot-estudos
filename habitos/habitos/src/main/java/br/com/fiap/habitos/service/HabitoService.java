package br.com.fiap.habitos.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.com.fiap.habitos.model.Habito;
import br.com.fiap.habitos.repository.HabitoRepository;

@Service //Serviço do Spring, fornece metodos de negócio para a aplicação
public class HabitoService {

    private final HabitoRepository habitoRepository;

    // Injeção por construtor: a dependência fica explícita, final e testável sem o Spring
    public HabitoService(HabitoRepository habitoRepository) {
        this.habitoRepository = habitoRepository;
    }

    public Habito salvar(Habito habito) {
        return habitoRepository.save(habito); //Salva o habito no banco de dados
    } // Método salvar recebe um objeto do tipo Habito  e retorna um objeto do tipo Habito, o método save é um método do Spring Data JPA que salva o objeto no banco de dados.

    public List<Habito> listarTodos() {
        return habitoRepository.findAll(); //Retorna uma lista de todos os habitos cadastrados no banco de dados
    }

    public Habito buscarPorId(Long id) {
        // findById devolve Optional: ou o hábito, ou a exceção que o handler converte em 404
        return habitoRepository.findById(id)
                .orElseThrow(() -> new HabitoNaoEncontradoException(id));
    }

    public void deletar(Long id) {
        habitoRepository.deleteById(id); //Deleta o habito do banco de dados pelo seu id, o método deleteById é um método do Spring Data JPA que deleta um objeto no banco de dados pelo seu id.
    }

    public Habito atualizar(Habito habito) {
        return habitoRepository.save(habito); //Atualiza o habito no banco de dados, o método save é um método do Spring Data JPA que atualiza um objeto no banco de dados.
    }

}
