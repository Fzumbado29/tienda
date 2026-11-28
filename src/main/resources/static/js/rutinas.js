// funcion para hacer un preview de una imagen 
function mostrarImagen(input) {
    if (input.files && input.files[0]) {
        const imagen = input.files[0];
        const maximo = 512 * 1024; //Se limita el tamaño a 512 Kb las imágenes.
        if (imagen.size <= maximo) {
            var lector = new FileReader();
            lector.onload = function (e) {
                $('#blah').attr('src', e.target.result).height(200);
            };
            lector.readAsDataURL(input.files[0]);
        } else {
            alert("La imagen seleccionada es muy grande... no debe superar los 512 Kb!");
        }
    }
}

//Para insertar información en el modal según el registro...
document.addEventListener('DOMContentLoaded', function () {
    const confirmModal = document.getElementById('confirmModal');
    if (!confirmModal) {
        return;
    }
    confirmModal.addEventListener('show.bs.modal', function (event) {
        const button = event.relatedTarget;
        document.getElementById('modalId').value = button.getAttribute('data-bs-id');
        document.getElementById('modalDescripcion').textContent = button.getAttribute('data-bs-descripcion');
    });
});

//Para quitar toast
setTimeout(() => {
    document.querySelectorAll('.toast').forEach(t => t.classList.remove('show'));
}, 4000);
function addCart(formulario) {
    const boton = $(formulario).find('button');
    const encabezadoCsrf = $("meta[name='_csrf_header']").attr('content');
    const tokenCsrf = $("meta[name='_csrf']").attr('content');
    boton.prop('disabled', true);

    $.ajax({
        url: formulario.action,
        type: 'POST',
        data: {idProducto: $(formulario).find('[name="idProducto"]').val()},
        beforeSend: function (xhr) {
            if (encabezadoCsrf && tokenCsrf) {
                xhr.setRequestHeader(encabezadoCsrf, tokenCsrf);
            }
        }
    }).done(function (respuesta) {
        $('#resultBlock').html(respuesta);
    }).fail(function (xhr) {
        const mensaje = $(xhr.responseText).filter('#errorCarrito').text().trim();
        alert(mensaje || 'No fue posible agregar el producto al carrito.');
    }).always(function () {
        boton.prop('disabled', false);
    });
}
