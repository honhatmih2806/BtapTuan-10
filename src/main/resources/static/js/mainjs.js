$(document).ready(function () {
    function renderTokenPreview() {
        $('#accessTokenPreview').text(localStorage.token || '');
        $('#refreshTokenPreview').text(localStorage.refreshToken || '');
    }

    function loadProfileAndUsers() {
        $.ajax({
            type: 'GET',
            url: '/users/me',
            dataType: 'json',
            contentType: 'application/json; charset=utf-8',
            beforeSend: function (xhr) {
                if (localStorage.token) {
                    xhr.setRequestHeader('Authorization', 'Bearer ' + localStorage.token);
                }
            },
            success: function (data) {
                $('#profile').html(data.fullName);
                $('#profileEmail').html(data.email);
                if (data.images) {
                    document.getElementById('images').src = data.images;
                }
            },
            error: function (e) {
                $('#feedback').html('<div class="alert alert-danger">Phien dang nhap het han hoac da bi thu hoi (revoked): ' + (e.responseText || '') + '</div>');
                localStorage.clear();
                setTimeout(function () {
                    window.location.href = '/login';
                }, 1500);
            }
        });

        $.ajax({
            type: 'GET',
            url: '/users/',
            dataType: 'json',
            beforeSend: function (xhr) {
                if (localStorage.token) {
                    xhr.setRequestHeader('Authorization', 'Bearer ' + localStorage.token);
                }
            },
            success: function (users) {
                var rows = (users || []).map(function (u) {
                    return '<tr>' +
                        '<td>' + u.id + '</td>' +
                        '<td><img src="' + (u.images || 'https://cdn-icons-png.flaticon.com/512/149/149071.png') + '" width="40" height="40" class="rounded-circle"></td>' +
                        '<td>' + u.fullName + '</td>' +
                        '<td>' + u.email + '</td>' +
                        '</tr>';
                }).join('');
                $('#usersTableBody').html(rows);
            }
        });
    }

    // Neu dang o trang /user/profile thi goi API /users/me va /users/ kem Bearer token
    if (window.location.pathname.indexOf('/user/profile') !== -1) {
        if (!localStorage.token) {
            window.location.href = '/login';
            return;
        }
        renderTokenPreview();
        loadProfileAndUsers();
    }

    // Ham Refresh Token
    $('#RefreshToken').click(function () {
        if (!localStorage.refreshToken) {
            alert('Khong co Refresh Token!');
            return;
        }
        $.ajax({
            type: 'POST',
            url: '/auth/refresh-token',
            dataType: 'json',
            contentType: 'application/json; charset=utf-8',
            data: JSON.stringify({ refreshToken: localStorage.refreshToken }),
            success: function (data) {
                localStorage.token = data.token;
                localStorage.refreshToken = data.refreshToken;
                renderTokenPreview();
                $('#feedback').html('<div class="alert alert-success">Refresh Token thanh cong! Token cu da bi thu hoi (revoked) trong DB.</div>');
                loadProfileAndUsers();
            },
            error: function (e) {
                $('#feedback').html('<div class="alert alert-danger">Refresh Token that bai: ' + (e.responseText || '') + '</div>');
            }
        });
    });

    // Ham Revoke Token & Dang xuat
    $('#Logout').click(function () {
        $.ajax({
            type: 'POST',
            url: '/auth/revoke',
            beforeSend: function (xhr) {
                if (localStorage.token) {
                    xhr.setRequestHeader('Authorization', 'Bearer ' + localStorage.token);
                }
            },
            complete: function () {
                localStorage.clear();
                window.location.href = '/login';
            }
        });
    });

    // Ham Login
    $('#Login').click(function () {
        var email = document.getElementById('email').value;
        var password = document.getElementById('password').value;
        var basicInfo = JSON.stringify({
            email: email,
            password: password
        });

        $.ajax({
            type: 'POST',
            url: '/auth/login',
            dataType: 'json',
            contentType: 'application/json; charset=utf-8',
            data: basicInfo,
            success: function (data) {
                localStorage.token = data.token;
                localStorage.refreshToken = data.refreshToken;
                window.location.href = '/user/profile';
            },
            error: function () {
                $('#authAlert').html('<div class="alert alert-danger">Login Failed! Sai email hoac mat khau.</div>');
            }
        });
    });

    // Ham Signup
    $('#Signup').click(function () {
        var payload = JSON.stringify({
            fullName: $('#regFullName').val(),
            email: $('#regEmail').val(),
            password: $('#regPassword').val(),
            images: $('#regImages').val()
        });

        $.ajax({
            type: 'POST',
            url: '/auth/signup',
            dataType: 'json',
            contentType: 'application/json; charset=utf-8',
            data: payload,
            success: function () {
                $('#signupModal').modal('hide');
                $('#authAlert').html('<div class="alert alert-success">Dang ky thanh cong! Hay dang nhap.</div>');
                $('#email').val($('#regEmail').val());
            },
            error: function (e) {
                alert('Dang ky that bai: ' + (e.responseText || 'Loi du lieu'));
            }
        });
    });
});
