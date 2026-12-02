package com.dgrill.controller;

import com.dgrill.dto.ProdutoForm;
import com.dgrill.entity.Produto;
import com.dgrill.exception.RegraDeNegocioException;
import com.dgrill.service.ProdutoService;
import jakarta.validation.Valid;
import java.util.function.Supplier;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class EstoqueController {

    private final ProdutoService produtoService;

    public EstoqueController(ProdutoService produtoService) {
        this.produtoService = produtoService;
    }

    @GetMapping("/")
    public String inicio() {
        return "redirect:/estoque";
    }

    @GetMapping("/estoque")
    public String listar(@RequestParam(name = "busca", required = false) String busca, Model model) {
        model.addAttribute("produtos", produtoService.listar(busca));
        model.addAttribute("metricas", produtoService.calcularMetricas());
        model.addAttribute("busca", busca);
        return "estoque";
    }

    @GetMapping("/estoque/novo")
    public String exibirFormulario(Model model) {
        model.addAttribute("produtoForm", new ProdutoForm());
        return "produto-form";
    }

    @PostMapping("/estoque")
    public String cadastrar(@Valid @ModelAttribute("produtoForm") ProdutoForm form,
                            BindingResult resultado,
                            RedirectAttributes mensagens) {
        if (resultado.hasErrors()) {
            return "produto-form";
        }
        Produto produto = produtoService.cadastrar(form);
        mensagens.addFlashAttribute("sucesso", "Produto \"" + produto.getNome() + "\" cadastrado com sucesso.");
        return "redirect:/estoque";
    }

    @PostMapping("/estoque/{id}/adicionar")
    public String adicionarEstoque(@PathVariable("id") Long id,
                                   @RequestParam(name = "quantidade", required = false) Integer quantidade,
                                   @RequestParam(name = "busca", required = false) String busca,
                                   RedirectAttributes mensagens) {
        return atualizarEstoque(mensagens, busca, () -> {
            Produto produto = produtoService.adicionarEstoque(id, quantidade);
            return "+%d em %s. Estoque atual: %d.".formatted(quantidade, produto.getNome(), produto.getQuantidade());
        });
    }

    @PostMapping("/estoque/{id}/remover")
    public String removerEstoque(@PathVariable("id") Long id,
                                 @RequestParam(name = "quantidade", required = false) Integer quantidade,
                                 @RequestParam(name = "busca", required = false) String busca,
                                 RedirectAttributes mensagens) {
        return atualizarEstoque(mensagens, busca, () -> {
            Produto produto = produtoService.removerEstoque(id, quantidade);
            return "-%d em %s. Estoque atual: %d.".formatted(quantidade, produto.getNome(), produto.getQuantidade());
        });
    }

    @PostMapping("/estoque/{id}/quantidade")
    public String definirQuantidade(@PathVariable("id") Long id,
                                    @RequestParam(name = "quantidade", required = false) Integer quantidade,
                                    @RequestParam(name = "busca", required = false) String busca,
                                    RedirectAttributes mensagens) {
        return atualizarEstoque(mensagens, busca, () -> {
            Produto produto = produtoService.definirQuantidade(id, quantidade);
            return "Quantidade de %s definida para %d.".formatted(produto.getNome(), produto.getQuantidade());
        });
    }

    private String atualizarEstoque(RedirectAttributes mensagens, String busca, Supplier<String> operacao) {
        try {
            mensagens.addFlashAttribute("sucesso", operacao.get());
        } catch (RegraDeNegocioException erro) {
            mensagens.addFlashAttribute("erro", erro.getMessage());
        }
        if (busca != null && !busca.isBlank()) {
            mensagens.addAttribute("busca", busca);
        }
        return "redirect:/estoque";
    }
}
