let submit_button = document.getElementById('submitButton');
submit_button.addEventListener("click", (event) => {
    event.preventDefault();  // Отменяем отправку формы
    regClientFunction();
});

function regClientFunction() {

    if (validateForm()) {
       let endpoint = '/users/regUser';

       let form = document.getElementById("regForm");
       function handleForm(event) {
               event.preventDefault();
       }
       form.addEventListener('submit', handleForm);

       let firstName = document.getElementById('firstName_input');
       let lastName = document.getElementById('lastName_input');
       let patronym = document.getElementById('patronym_input');
       let login = document.getElementById('login_input');
       let password = document.getElementById('pass_input');
       let city = document.getElementById('cities');
       localStorage.setItem("newClientName", firstName.value);
       let dob = document.getElementById('dob_input').value.split('-');
       let day = dob[2];
       let month = dob[1];
       let year = dob[0];

       let client = {
            "firstName": firstName.value,
            "lastName": lastName.value,
            "patronym": patronym.value,
            "login": login.value,
            "password": password.value,
            "dateOfBirth": [year, month, day].join('-'),
            "cityName": city.value,
            "role": "ROLE_USER"
       };


       const requestOptions = {
           method: 'POST',
           headers: {'Content-Type': 'application/json;charset=utf-8'},
           body: JSON.stringify(client)
       };

       fetch(endpoint, requestOptions)
        .then(response => response.json())
        .then(data => {
          let reply = document.getElementById('reply');
          if(data.code != 200) {
            reply.innerHTML = data.message;
          }
          else {
            window.location.href = "/forAll/public/regSuccess.html";
          }
        })
        .catch(error => {
            console.error('There was a problem with the fetch operation:', error);
        });
    }
}

function validateForm() {
    const firstName_input = document.getElementById('firstName_input');
    const lastName_input = document.getElementById('lastName_input');
    const patronym_input = document.getElementById('patronym_input');
    const emailInput = document.getElementById("login_input").value;
    const passwordInput = document.getElementById("pass_input").value;
    const reply = document.getElementById("reply");

    if ((firstName_input && lastName_input && patronym_input && emailInput && passwordInput) === "") {
        alert("Введите все данные!");
        return false;
    }

    // Регулярное выражение для проверки почты
    const emailPattern = /^[a-z0-9._%+-]+@[a-z0-9.-]+\.[a-z]{2,}$/;
    if (emailInput.length > 30) {
        alert("Адрес электронной почты не должен превышать 30 символов!");
        return false;
    }
    if (!emailPattern.test(emailInput)) {
        alert("Некорректный формат почты!");
        return false;
    }

    // Регулярное выражение для проверки пароля
    const passwordPattern = /^[A-Za-z\d@$!%*?&]{10,30}$/;
    if (!passwordPattern.test(passwordInput)) {
        alert("Пароль должен содержать от 10 до 30 символов, включая латинские буквы, цифры и спецсимволы!");
        return false;
    }

    reply.textContent = "";  // Сброс сообщения об ошибке
    return true;  // Разрешаем отправку формы
}
