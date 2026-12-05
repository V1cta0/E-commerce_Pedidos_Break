import { Container, Nav, Navbar } from "react-bootstrap";

const PAGINAS = [
  { id: "dashboard", rotulo: "Painel" },
  { id: "pedidos", rotulo: "Pedidos" },
  { id: "produtos", rotulo: "Produtos" },
  { id: "clientes", rotulo: "Clientes" },
];

export default function NavBar({ paginaAtual, aoNavegar }) {
  return (
    <Navbar bg="dark" variant="dark" expand="md" sticky="top" className="shadow-sm">
      <Container>
        <Navbar.Brand role="button" onClick={() => aoNavegar("dashboard")}>
          E-commerce <span className="text-warning">Pedidos Break</span>
        </Navbar.Brand>
        <Navbar.Toggle aria-controls="menu-principal" />
        <Navbar.Collapse id="menu-principal">
          <Nav className="ms-auto">
            {PAGINAS.map((pagina) => (
              <Nav.Link
                key={pagina.id}
                active={paginaAtual === pagina.id}
                onClick={() => aoNavegar(pagina.id)}
              >
                {pagina.rotulo}
              </Nav.Link>
            ))}
          </Nav>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
}
