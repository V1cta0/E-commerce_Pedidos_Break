import { useState } from "react";
import { Container } from "react-bootstrap";
import NavBar from "./components/NavBar";
import Clientes from "./pages/Clientes";
import Dashboard from "./pages/Dashboard";
import Pedidos from "./pages/Pedidos";
import Produtos from "./pages/Produtos";

export default function App() {
  // Navegação por renderização condicional: guarda qual página está aberta.
  const [pagina, setPagina] = useState("dashboard");

  return (
    <div className="d-flex flex-column min-vh-100">
      <NavBar paginaAtual={pagina} aoNavegar={setPagina} />

      <Container as="main" className="py-4 flex-grow-1">
        {pagina === "dashboard" && <Dashboard />}
        {pagina === "pedidos" && <Pedidos />}
        {pagina === "produtos" && <Produtos />}
        {pagina === "clientes" && <Clientes />}
      </Container>

      <footer className="text-center text-muted small py-3 border-top bg-white">
        Desenvolvimento Back-end - CSTADS601 - E-commerce Pedidos Break
      </footer>
    </div>
  );
}
