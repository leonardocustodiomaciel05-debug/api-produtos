package com.example.api_produtos.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.example.api_produtos.model.Produto;
import com.example.api_produtos.repository.ProdutoRepository;

@RestController
public class ProdutoController {

    private final ProdutoRepository repository;

    public ProdutoController(ProdutoRepository repository) {
        this.repository = repository;
    }

    @PostMapping("/produtos")
    public ResponseEntity<?> cadastrar(@RequestBody Produto produto) {
        try {
            if (produto.getCodigo() == null || produto.getNome() == null || produto.getNome().isBlank()
                    || produto.getPreco() == null || produto.getPreco() < 0
                    || produto.getMarca() == null || produto.getMarca().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Dados inválidos. Informe codigo, nome, preco e marca.");
            }

            if (repository.existsById(produto.getCodigo())) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Já existe um produto com o código " + produto.getCodigo() + ".");
            }

            Produto salvo = repository.save(produto);
            return ResponseEntity.status(HttpStatus.CREATED).body(salvo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Erro ao cadastrar produto.");
        }
    }

    @GetMapping("/produtos")
    public ResponseEntity<List<Produto>> listarTodos() {
        return ResponseEntity.ok(repository.findAll());
    }

    @GetMapping("/produtos/{codigo}")
    public ResponseEntity<?> buscarPorCodigo(@PathVariable Long codigo) {
        Optional<Produto> produto = repository.findById(codigo);
        if (produto.isPresent()) {
            return ResponseEntity.ok(produto.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body("Produto com código " + codigo + " não encontrado.");
    }

    @PutMapping("/produtos/{codigo}")
    public ResponseEntity<?> atualizar(@PathVariable Long codigo, @RequestBody Produto dados) {
        try {
            Optional<Produto> existenteOpt = repository.findById(codigo);
            if (existenteOpt.isEmpty()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Produto com código " + codigo + " não encontrado para atualização.");
            }

            if (dados.getNome() == null || dados.getNome().isBlank()
                    || dados.getPreco() == null || dados.getPreco() < 0
                    || dados.getMarca() == null || dados.getMarca().isBlank()) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Dados inválidos para atualização.");
            }

            Produto existente = existenteOpt.get();
            existente.setNome(dados.getNome());
            existente.setPreco(dados.getPreco());
            existente.setMarca(dados.getMarca());

            return ResponseEntity.ok(repository.save(existente));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Erro ao atualizar produto.");
        }
    }

    @DeleteMapping("/produto/{codigo}")
    public ResponseEntity<?> excluir(@PathVariable Long codigo) {
        try {
            if (!repository.existsById(codigo)) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Produto com código " + codigo + " não encontrado para exclusão.");
            }

            repository.deleteById(codigo);
            return ResponseEntity.ok("Produto excluído com sucesso.");
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Erro ao excluir produto.");
        }
    }
}