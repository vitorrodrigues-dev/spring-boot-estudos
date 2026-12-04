package br.com.fiap.habitos.service;

import java.util.List;
import java.util.Optional;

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

    public Habito listarPorId(Long id) {
        Optional<Habito> habitoOptional = habitoRepository.findById(id); //Retorna um objeto do tipo Optional<Habito> que pode ou não conter um objeto do tipo Habito, o método findById é um método do Spring Data JPA que busca um objeto no banco de dados pelo seu id.

        if(habitoOptional.isPresent()) { //isPresent() verifica se o objeto Optional contém um objeto do tipo Habito, se sim, retorna o objeto do tipo Habito contido no Optional, caso contrário, lança uma exceção.
            return habitoOptional.get(); //Retorna o objeto do tipo Habito contido no Optional<Habito>
        } else {
            throw new RuntimeException("Habito não encontrado");
        }
    }

    public void deletar(Long id) {
        habitoRepository.deleteById(id); //Deleta o habito do banco de dados pelo seu id, o método deleteById é um método do Spring Data JPA que deleta um objeto no banco de dados pelo seu id.
    }

    public Habito atualizar(Habito habito) {
        return habitoRepository.save(habito); //Atualiza o habito no banco de dados, o método save é um método do Spring Data JPA que atualiza um objeto no banco de dados.
    }

}
