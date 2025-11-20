using Microsoft.AspNetCore.Mvc;
using System.Data.SqlClient;
using ApiMovil.Models;

namespace ApiMovil.Controllers;

[ApiController]
[Route("api/[controller]")]
public class UsuariosController : ControllerBase
{
    private readonly IConfiguration _configuration;
    private readonly ILogger<UsuariosController> _logger;

    public UsuariosController(IConfiguration configuration, ILogger<UsuariosController> logger)
    {
        _configuration = configuration;
        _logger = logger;
    }

    // GET: api/usuarios
    [HttpGet]
    public async Task<ActionResult<IEnumerable<Usuario>>> GetUsuarios()
    {
        try
        {
            _logger.LogInformation("GET api/usuarios - Consultando usuarios desde api_movil");

            var connectionString = _configuration.GetConnectionString("DefaultConnection");
            var usuarios = new List<Usuario>();

            using (var connection = new SqlConnection(connectionString))
            {
                await connection.OpenAsync();
                
                var query = "SELECT IdUsuario, Nombre, Email, Telefono, IdRol FROM usuarios ORDER BY Nombre";
                
                using (var command = new SqlCommand(query, connection))
                using (var reader = await command.ExecuteReaderAsync())
                {
                    while (await reader.ReadAsync())
                    {
                        usuarios.Add(new Usuario
                        {
                            IdUsuario = reader.GetInt32(0),
                            Nombre = reader.GetString(1),
                            Email = reader.GetString(2),
                            Telefono = reader.IsDBNull(3) ? string.Empty : reader.GetString(3),
                            IdRol = reader.GetInt32(4)
                        });
                    }
                }
            }

            _logger.LogInformation($"GET api/usuarios - Encontrados {usuarios.Count} usuarios");

            return Ok(usuarios);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error al obtener usuarios desde api_movil");
            return StatusCode(500, new { error = "Error al obtener usuarios", message = ex.Message });
        }
    }

    // GET: api/usuarios/5
    [HttpGet("{id}")]
    public async Task<ActionResult<Usuario>> GetUsuario(int id)
    {
        try
        {
            var connectionString = _configuration.GetConnectionString("DefaultConnection");
            Usuario? usuario = null;

            using (var connection = new SqlConnection(connectionString))
            {
                await connection.OpenAsync();
                
                var query = "SELECT IdUsuario, Nombre, Email, Telefono, IdRol FROM usuarios WHERE IdUsuario = @IdUsuario";
                
                using (var command = new SqlCommand(query, connection))
                {
                    command.Parameters.AddWithValue("@IdUsuario", id);
                    
                    using (var reader = await command.ExecuteReaderAsync())
                    {
                        if (await reader.ReadAsync())
                        {
                            usuario = new Usuario
                            {
                                IdUsuario = reader.GetInt32(0),
                                Nombre = reader.GetString(1),
                                Email = reader.GetString(2),
                                Telefono = reader.IsDBNull(3) ? string.Empty : reader.GetString(3),
                                IdRol = reader.GetInt32(4)
                            };
                        }
                    }
                }
            }

            if (usuario == null)
            {
                return NotFound();
            }

            return Ok(usuario);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, $"Error al obtener usuario {id} desde api_movil");
            return StatusCode(500, new { error = "Error al obtener usuario", message = ex.Message });
        }
    }

    // POST: api/usuarios
    [HttpPost]
    public async Task<ActionResult<Usuario>> CreateUsuario([FromBody] Usuario usuario)
    {
        try
        {
            _logger.LogInformation($"POST api/usuarios - Creando usuario: {usuario.Nombre}");

            if (string.IsNullOrWhiteSpace(usuario.Nombre))
            {
                return BadRequest(new { error = "El nombre es requerido" });
            }

            if (string.IsNullOrWhiteSpace(usuario.Email))
            {
                return BadRequest(new { error = "El email es requerido" });
            }

            var connectionString = _configuration.GetConnectionString("DefaultConnection");
            Usuario? createdUsuario = null;

            using (var connection = new SqlConnection(connectionString))
            {
                await connection.OpenAsync();
                
                // Insertar usuario y obtener el ID generado
                var query = @"INSERT INTO usuarios (Nombre, Email, Telefono, IdRol) 
                              OUTPUT INSERTED.IdUsuario, INSERTED.Nombre, INSERTED.Email, INSERTED.Telefono, INSERTED.IdRol
                              VALUES (@Nombre, @Email, @Telefono, @IdRol)";
                
                using (var command = new SqlCommand(query, connection))
                {
                    command.Parameters.AddWithValue("@Nombre", usuario.Nombre);
                    command.Parameters.AddWithValue("@Email", usuario.Email);
                    command.Parameters.AddWithValue("@Telefono", string.IsNullOrWhiteSpace(usuario.Telefono) ? (object)DBNull.Value : usuario.Telefono);
                    command.Parameters.AddWithValue("@IdRol", usuario.IdRol);
                    
                    using (var reader = await command.ExecuteReaderAsync())
                    {
                        if (await reader.ReadAsync())
                        {
                            createdUsuario = new Usuario
                            {
                                IdUsuario = reader.GetInt32(0),
                                Nombre = reader.GetString(1),
                                Email = reader.GetString(2),
                                Telefono = reader.IsDBNull(3) ? string.Empty : reader.GetString(3),
                                IdRol = reader.GetInt32(4)
                            };
                        }
                    }
                }
            }

            if (createdUsuario == null)
            {
                return StatusCode(500, new { error = "Error al crear usuario", message = "No se pudo obtener el usuario creado" });
            }

            _logger.LogInformation($"POST api/usuarios - Usuario creado exitosamente con ID: {createdUsuario.IdUsuario}");

            return CreatedAtAction(nameof(GetUsuario), new { id = createdUsuario.IdUsuario }, createdUsuario);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error al crear usuario en api_movil");
            return StatusCode(500, new { error = "Error al crear usuario", message = ex.Message });
        }
    }
}
