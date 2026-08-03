package br.com.sysmanutencao.repository;

import br.com.sysmanutencao.model.Anuncio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    List<Anuncio> findAllByOrderByDataCriacaoDesc();

    List<Anuncio> findByAtivoTrueAndPosicaoIgnoreCase(String posicao);
}