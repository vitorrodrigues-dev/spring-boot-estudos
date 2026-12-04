package br.com.fiap.habitos.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.com.fiap.habitos.model.Habito;
import br.com.fiap.habitos.model.HabitoRequest;
import br.com.fiap.habitos.repository.HabitoRepository;

@Service //Serviço do Spring, fornece metodos de negócio para a aplicação
public class HabitoService {

    private final HabitoRepository habitoRepository;

    // Injeção por construtor: a dependência fica explícita, final e testável sem o Spring
    public HabitoService(HabitoRepository habitoRepository) {
        this.habitoRepository = habitoRepository;
    }

    public Habito salvar(HabitoRequest request) {
        // Sempre uma entidade nova: o id vem da sequence, nunca do cliente
        Habito habito = new Habito();
        copiarDados(request, habito);
        return habitoRepository.save(habito);
    }

    // Passa os dados validados do request para a entidade que vai ao banco
    private void copiarDados(HabitoRequest request, Habito habito) {
        habito.setNome(request.nome());
        habito.setDescricao(request.descricao());
        habito.setInicio(request.inicio());
        habito.setVezesPorSemana(request.vezesPorSemana());
    }

    public List<Habito> listarTodos() {
        return habitoRepository.findAll(); //Retorna uma lista de todos os habitos cadastrados no banco de dados
    }

    public Habito buscarPorId(Long id) {
        // findById devolve Optional: ou o hábito, ou a exceção que o handler converte em 404
        return habitoRepository.findById(id)
                .orElseThrow(() -> new HabitoNaoEncontradoException(id));
    }

    // @Transactional: a busca e a exclusão acontecem na mesma transação
    @Transactional
    public void excluir(Long id) {
        // Busca antes para responder 404; o deleteById ignoraria em silêncio um id inexistente
        Habito habito = buscarPorId(id);
        habitoRepository.delete(habito);
    }

    // @Transactional: a busca e a atualização acontecem na mesma transação
    @Transactional
    public Habito atualizar(Long id, HabitoRequest request) {
        // O id vem da URL: se não existir, buscarPorId lança a exceção que vira 404
        Habito habito = buscarPorId(id);
        copiarDados(request, habito);
        return habitoRepository.save(habito);
    }

}
