package com.acme.cars.service;

import com.acme.cars.dto.CarroRequest;
import com.acme.cars.exception.ConflitoException;
import com.acme.cars.exception.RecursoNaoEncontradoException;
import com.acme.cars.exception.RequisicaoInvalidaException;
import com.acme.cars.model.Carro;
import com.acme.cars.payload.CriteriaRequest;
import com.acme.cars.repository.CarroRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CarroService {
    private final CarroRepository carroRepository;
    private final EntityManager entityManager;

    public List<Carro> listarTodos() {
        return carroRepository.findAll();
    }

    public Carro buscarPorId(Long id) {
        return carroRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Carro não encontrado com id: " + id));
    }

    public Carro criar(CarroRequest request) {
        return carroRepository.save(request.toEntity());
    }

    @Transactional
    public Carro atualizar(Long id, CarroRequest request) {
        if (request.version() == null) {
            throw new RequisicaoInvalidaException("O campo version é obrigatório para atualizar.");
        }
        Carro carro = buscarPorId(id);
        if (!Objects.equals(carro.getVersion(), request.version())) {
            throw new ConflitoException("Este carro foi alterado por outra pessoa. Recarregue os dados e tente de novo.");
        }
        request.applyTo(carro);
        return carroRepository.saveAndFlush(carro); // flush: a versão nova já volta na resposta
    }

    public void deletar(Long id) {
        carroRepository.delete(buscarPorId(id));
    }

    public long count() {
        return carroRepository.count();
    }

    public List<Carro> getAllPaginado(int page, int size) {
        return carroRepository.findAll(PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "id"))).getContent();
    }

    public List<Carro> search(CriteriaRequest criteria) {
        CriteriaBuilder cb = entityManager.getCriteriaBuilder();
        CriteriaQuery<Carro> query = cb.createQuery(Carro.class);
        Root<Carro> root = query.from(Carro.class);

        List<Predicate> filtros = new ArrayList<>();
        adicionarFiltro(filtros, cb, root, "modelo", criteria.getModelo());
        adicionarFiltro(filtros, cb, root, "fabricante", criteria.getFabricante());
        adicionarFiltro(filtros, cb, root, "pais", criteria.getPais());

        query.where(filtros.toArray(Predicate[]::new));
        return entityManager.createQuery(query).getResultList();
    }

    private void adicionarFiltro(List<Predicate> filtros, CriteriaBuilder cb, Root<Carro> root,
                                 String campo, Optional<String> valor) {
        valor.map(String::trim).filter(v -> !v.isEmpty()).ifPresent(v ->
                filtros.add(cb.like(cb.lower(root.<String>get(campo)),
                        "%" + escaparCuringas(v.toLowerCase()) + "%", '\\')));
    }

    private static String escaparCuringas(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
}
