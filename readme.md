# Trabalho de Testes com Selenium - Gestão de Qualidade de Software

Esse trabalho tem como intuito de testar uma aplicação (que realizamos para a matéria de Programação Web, uma loja de miniatura) utilizando Selenium com `unittest`.
Os testes ficam em `tests/selenium/test_miniaturas_selenium.py` e usam Selenium com `unittest`.

## → Passo a passo para executar

1. subir o banco PostgreSQL usado pelo projeto, caso necessário:

```powershell
docker compose up -d
```

2. rodar a aplicação Spring Boot:

```powershell
.\mvnw.cmd spring-boot:run
```

Os tests acessam o `http://localhost:8080`, usando o usuário `admin` e senha `admin123`.
sendo possível alterar pela linha de comando:
```powershell
$env:MINIATURAS_BASE_URL="http://localhost:8080"
$env:MINIATURAS_ADMIN_USER="admin"
$env:MINIATURAS_ADMIN_PASSWORD="admin123"
$env:SELENIUM_HEADLESS="1"
```

## → Explicação de cada teste

1. `test_01_cadastro_de_miniatura_com_sucesso`

   Faz login como administrador, acessa `/cadastro`, preenche modelo, fabricante, preço e tamanho, envia o formulário e verifica se o usuário foi redirecionado para `/admin`. Depois confere se a miniatura cadastrada aparece na tabela administrativa.

2. `test_02_cadastro_com_campo_obrigatorio_vazio`

   Faz login, abre o formulário de cadastro e deixa o campo obrigatório `modelo` vazio. Ao enviar, o sistema deve continuar na tentativa de salvar e mostrar o alerta de erro `Corrija os erros no formulário antes de prosseguir`.

3. `test_03_mensagem_de_sucesso_apos_cadastro`

   Cadastra uma miniatura válida e verifica especificamente se a mensagem de sucesso `Feito com Sucesso` aparece na tela após o redirecionamento para o painel administrativo.

4. `test_04_mensagem_de_erro_para_detalhe_inexistente`

   Acessa uma página de detalhe com um ID inexistente (`/detalhe/999999999`). O teste verifica se o sistema exibe a página de erro e se o texto informa que o recurso não foi encontrado.

5. `test_05_quantidade_e_ordem_dos_itens_no_painel_admin`

   Conta quantos itens existem no painel administrativo, cadastra três novas miniaturas e confere se a quantidade aumentou em três. Também verifica se essas três miniaturas aparecem na tabela na mesma ordem em que foram cadastradas.

6. `test_06_navegacao_entre_home_detalhe_e_carrinho`

   Cadastra uma miniatura, vai para a Home, abre a página de detalhes desse item, adiciona ao carrinho e navega para `/verCarrinho`. O teste confirma que o usuário chegou à página do carrinho e que o item escolhido está listado nela.

## → Resultados dos testes

- comando para executar os testes:
```powershell
.\venv\Scripts\python.exe -m unittest tests.selenium.test_miniaturas_selenium -v
```
- resultado obtido:
> *Tela do terminal no sucesso da execução dos testes*  
![Dashboard adm](print_teste.png)

## → Discentes

Estaa tividade foi realizada pelos alunos: [**Beatriz Souto**](https://github.com/beatrizsouto3) e [**Alan Deyvison**](https://github.com/AlanDeyvison) com propósito de entregar um projeto acadêmico de acordo com o que foi pedido.