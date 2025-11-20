using Microsoft.AspNetCore.Mvc;
using System.Data.SqlClient;
using ApiMovil.Models;

namespace ApiMovil.Controllers;

[ApiController]
[Route("api/[controller]")]
public class RolesController : ControllerBase
{
    private readonly IConfiguration _configuration;
    private readonly ILogger<RolesController> _logger;

    public RolesController(IConfiguration configuration, ILogger<RolesController> logger)
    {
        _configuration = configuration;
        _logger = logger;
    }

    // GET: api/roles
    [HttpGet]
    public async Task<ActionResult<IEnumerable<Rol>>> GetRoles()
    {
        try
        {
            _logger.LogInformation("GET api/roles - Consultando roles desde api_movil");

            var connectionString = _configuration.GetConnectionString("DefaultConnection");
            var roles = new List<Rol>();

            using (var connection = new SqlConnection(connectionString))
            {
                await connection.OpenAsync();
                
                var query = "SELECT IdRol, Nombre FROM roles ORDER BY Nombre";
                
                using (var command = new SqlCommand(query, connection))
                using (var reader = await command.ExecuteReaderAsync())
                {
                    while (await reader.ReadAsync())
                    {
                        roles.Add(new Rol
                        {
                            IdRol = reader.GetInt32(0),
                            Nombre = reader.GetString(1)
                        });
                    }
                }
            }

            _logger.LogInformation($"GET api/roles - Encontrados {roles.Count} roles");

            return Ok(roles);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, "Error al obtener roles desde api_movil");
            return StatusCode(500, new { error = "Error al obtener roles", message = ex.Message });
        }
    }

    // GET: api/roles/5
    [HttpGet("{id}")]
    public async Task<ActionResult<Rol>> GetRol(int id)
    {
        try
        {
            var connectionString = _configuration.GetConnectionString("DefaultConnection");
            Rol? rol = null;

            using (var connection = new SqlConnection(connectionString))
            {
                await connection.OpenAsync();
                
                var query = "SELECT IdRol, Nombre FROM roles WHERE IdRol = @IdRol";
                
                using (var command = new SqlCommand(query, connection))
                {
                    command.Parameters.AddWithValue("@IdRol", id);
                    
                    using (var reader = await command.ExecuteReaderAsync())
                    {
                        if (await reader.ReadAsync())
                        {
                            rol = new Rol
                            {
                                IdRol = reader.GetInt32(0),
                                Nombre = reader.GetString(1)
                            };
                        }
                    }
                }
            }

            if (rol == null)
            {
                return NotFound();
            }

            return Ok(rol);
        }
        catch (Exception ex)
        {
            _logger.LogError(ex, $"Error al obtener rol {id} desde api_movil");
            return StatusCode(500, new { error = "Error al obtener rol", message = ex.Message });
        }
    }
}
