import os
import time
import unittest

from selenium import webdriver
from selenium.common.exceptions import TimeoutException
from selenium.webdriver.chrome.options import Options as ChromeOptions
from selenium.webdriver.common.by import By
from selenium.webdriver.support import expected_conditions as EC
from selenium.webdriver.support.ui import Select, WebDriverWait


BASE_URL = os.getenv("MINIATURAS_BASE_URL", "http://localhost:8080")
ADMIN_USER = os.getenv("MINIATURAS_ADMIN_USER", "admin")
ADMIN_PASSWORD = os.getenv("MINIATURAS_ADMIN_PASSWORD", "admin123")


class MiniaturasSeleniumTests(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        options = ChromeOptions()
        if os.getenv("SELENIUM_HEADLESS", "1") != "0":
            options.add_argument("--headless=new")
        options.add_argument("--window-size=1366,900")
        options.add_argument("--disable-gpu")
        options.add_argument("--no-sandbox")

        cls.driver = webdriver.Chrome(options=options)
        cls.wait = WebDriverWait(cls.driver, 10)
        cls.base_url = BASE_URL.rstrip("/")

    @classmethod
    def tearDownClass(cls):
        cls.driver.quit()

    def setUp(self):
        self.driver.delete_all_cookies()

    def open_path(self, path):
        self.driver.get(f"{self.base_url}{path}")

    def login_as_admin(self):
        self.open_path("/login")
        self.wait.until(EC.visibility_of_element_located((By.NAME, "username"))).send_keys(ADMIN_USER)
        self.driver.find_element(By.NAME, "password").send_keys(ADMIN_PASSWORD)
        self.driver.find_element(By.CSS_SELECTOR, "button[type='submit']").click()
        self.wait.until(EC.presence_of_element_located((By.LINK_TEXT, "Sair")))

    def unique_model(self, suffix):
        return f"Teste Selenium {suffix} {int(time.time() * 1000)}"

    def create_miniatura(self, modelo=None, fabricante="Fabricante Selenium", preco="79", tamanho="M"):
        modelo = modelo or self.unique_model("Cadastro")
        self.open_path("/cadastro")
        self.wait.until(EC.visibility_of_element_located((By.ID, "modelo"))).send_keys(modelo)
        self.driver.find_element(By.ID, "fabricante").send_keys(fabricante)
        self.driver.find_element(By.ID, "preco").send_keys(preco)
        Select(self.driver.find_element(By.ID, "tamanho")).select_by_value(tamanho)
        self.driver.find_element(By.CSS_SELECTOR, "button[type='submit']").click()
        self.wait.until(EC.url_contains("/admin"))
        return modelo

    def table_models(self):
        self.open_path("/admin")
        self.wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, "table.admin-table")))
        return [cell.text for cell in self.driver.find_elements(By.CSS_SELECTOR, "td.admin-model-cell")]

    def visible_text(self):
        return self.driver.find_element(By.TAG_NAME, "body").text

    def test_01_cadastro_de_miniatura_com_sucesso(self):
        self.login_as_admin()
        modelo = self.create_miniatura()

        self.assertIn("/admin", self.driver.current_url)
        self.assertIn(modelo, self.table_models())

    def test_02_cadastro_com_campo_obrigatorio_vazio(self):
        self.login_as_admin()
        self.open_path("/cadastro")
        self.wait.until(EC.visibility_of_element_located((By.ID, "fabricante"))).send_keys("Fabricante Selenium")
        self.driver.find_element(By.ID, "preco").send_keys("59")
        Select(self.driver.find_element(By.ID, "tamanho")).select_by_value("P")
        self.driver.find_element(By.CSS_SELECTOR, "button[type='submit']").click()

        error_alert = self.wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, ".alert-danger")))
        self.assertIn("Corrija os erros", error_alert.text)
        self.assertIn("/salvar", self.driver.current_url)

    def test_03_mensagem_de_sucesso_apos_cadastro(self):
        self.login_as_admin()
        self.create_miniatura(self.unique_model("MensagemSucesso"))

        success_alert = self.wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, ".alert-success")))
        self.assertIn("Feito com Sucesso", success_alert.text)

    def test_04_mensagem_de_erro_para_detalhe_inexistente(self):
        self.login_as_admin()
        self.open_path("/detalhe/999999999")

        self.wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, ".error-card")))
        page_text = self.visible_text().lower()
        self.assertIn("página não encontrada", page_text)
        self.assertIn("encontrado", page_text)

    def test_05_quantidade_e_ordem_dos_itens_no_painel_admin(self):
        self.login_as_admin()
        before_count = len(self.table_models())
        modelos_criados = [
            self.create_miniatura(self.unique_model("Ordem 1")),
            self.create_miniatura(self.unique_model("Ordem 2")),
            self.create_miniatura(self.unique_model("Ordem 3")),
        ]

        modelos_na_tabela = self.table_models()
        self.assertEqual(before_count + 3, len(modelos_na_tabela))
        indices = [modelos_na_tabela.index(modelo) for modelo in modelos_criados]
        self.assertEqual(indices, sorted(indices))

    def test_06_navegacao_entre_home_detalhe_e_carrinho(self):
        self.login_as_admin()
        modelo = self.create_miniatura(self.unique_model("Navegacao"))

        self.open_path("/")
        self.wait.until(
            EC.visibility_of_element_located(
                (By.XPATH, f"//div[contains(@class, 'miniaturas-grid')]//h5[contains(normalize-space(), '{modelo}')]")
            )
        )
        detalhe_link = self.driver.find_element(
            By.XPATH,
            f"//h5[contains(normalize-space(), '{modelo}')]/ancestor::div[contains(@class, 'card-body')]//a[contains(., 'Detalhes')]",
        )
        detalhe_link.click()
        self.wait.until(EC.visibility_of_element_located((By.XPATH, f"//h2[contains(normalize-space(), '{modelo}')]")))
        self.assertIn("/detalhe/", self.driver.current_url)

        self.driver.find_element(By.LINK_TEXT, "Adicionar ao Carrinho").click()
        self.wait.until(EC.url_to_be(f"{self.base_url}/"))
        self.driver.find_element(By.CSS_SELECTOR, ".nav-cart-link").click()
        self.wait.until(EC.visibility_of_element_located((By.CSS_SELECTOR, ".cart-page")))

        self.assertIn("/verCarrinho", self.driver.current_url)
        self.assertIn(modelo, self.visible_text())


if __name__ == "__main__":
    try:
        unittest.main(verbosity=2)
    except TimeoutException as exc:
        raise AssertionError(
            "Tempo esgotado aguardando a interface. Verifique se a aplicação está rodando "
            f"em {BASE_URL} e se o banco de dados está disponível."
        ) from exc
