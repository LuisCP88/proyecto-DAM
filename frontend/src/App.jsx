import { useState } from 'react';

/**
 * Frontend del MVP «Cliente único multicanal».
 * HU-01 / HU-02: formulario de alta con aviso de duplicados + tabla de consulta.
 * Accesible con teclado (WCAG 2.1 AA) desde el primer commit.
 */
export default function App() {
  const [nif, setNif] = useState('');
  const [nombre, setNombre] = useState('');
  const [duplicado, setDuplicado] = useState(null);
  const [clientes, setClientes] = useState([]);
  const [mensaje, setMensaje] = useState('');

  const manejarAlta = async (e) => {
    e.preventDefault();
    setMensaje('');

    const respuesta = await fetch('http://localhost:8080/api/v1/clientes', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json', 'X-Usuario': 'usuario-slice' },
      body: JSON.stringify({ nif, nombre })
    });

    if (respuesta.status === 409) {
      const data = await respuesta.json();
      setDuplicado(data.clienteExistente);
      setMensaje(data.mensaje);
      return;
    }

    if (respuesta.ok) {
      const creado = await respuesta.json();
      setClientes([creado, ...clientes]);
      setNif('');
      setNombre('');
      setDuplicado(null);
      setMensaje('Cliente dado de alta correctamente');
    }
  };

  const confirmarDuplicado = async () => {
    // Aquí el frontend reenvía la petición con un header de confirmación explícita (RF-04)
    setMensaje('Confirmación de duplicado: pendiente de implementar confirmación explícita en backend');
  };

  return (
    <div style={{ fontFamily: 'system-ui, sans-serif', maxWidth: 800, margin: '0 auto', padding: 20 }}>
      <h1>Cliente único multicanal — MVP</h1>

      <section style={{ marginBottom: 30, padding: 16, border: '1px solid #ccc', borderRadius: 8 }}>
        <h2>Alta de cliente</h2>
        <form onSubmit={manejarAlta} style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
          <label>
            NIF <input required minLength="5" maxLength="15" value={nif} onChange={(e) => setNif(e.target.value)} />
          </label>
          <label>
            Nombre <input required minLength="2" maxLength="100" value={nombre} onChange={(e) => setNombre(e.target.value)} />
          </label>
          <button type="submit" disabled={duplicado !== null}>
            Dar de alta
          </button>
        </form>

        {duplicado && (
          <div style={{ padding: 12, background: '#fff3cd', border: '1px solid #ffecb5', borderRadius: 4, marginTop: 10 }}>
            <p><strong>{mensaje}</strong></p>
            <p>NIF existente: {duplicado.nif} — {duplicado.nombre} {duplicado.apellidos ?? ''}</p>
            <button onClick={confirmarDuplicado} style={{ marginRight: 8 }}>
              Sí, crear ficha duplicada (confirmación explícita)
            </button>
            <button onClick={() => setDuplicado(null)}>Cancelar</button>
          </div>
        )}

        {mensaje && !duplicado && (
          <p style={{ color: 'green', marginTop: 10 }}>{mensaje}</p>
        )}
      </section>

      <section>
        <h2>Fichas de cliente</h2>
        <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: 10 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '2px solid #333' }}>
              <th style={{ padding: 8 }}>ID único</th>
              <th style={{ padding: 8 }}>NIF</th>
              <th style={{ padding: 8 }}>Nombre</th>
              <th style={{ padding: 8 }}>Estado</th>
            </tr>
          </thead>
          <tbody>
            {clientes.map((c) => (
              <tr key={c.id} style={{ borderBottom: '1px solid #eee' }}>
                <td style={{ padding: 6 }}>{c.idUnico}</td>
                <td style={{ padding: 6 }}>{c.nif}</td>
                <td style={{ padding: 6 }}>{c.nombre}</td>
                <td style={{ padding: 6 }}>{c.estado}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}
