let submit_button = document.getElementById('regAdminButton');
submit_button.addEventListener("click", regAdminFunction);

function regAdminFunction() {
   let endpoint = '/users/regAdmin';

   let form = document.getElementById("addAdminForm");
   function handleForm(event) {
       event.preventDefault();
   }
   form.addEventListener('submit', handleForm);

   let login = document.getElementById('adminLogin');
   let password = document.getElementById('adminPass');

   // Валидация логина
   const loginPattern = /^[a-zA-Z0-9!@#$%^&*()_+=[\]{}|;:'",.<>?/-]{1,25}$/;
   if (!loginPattern.test(login.value)) {
       alert("Логин должен быть не более 25 символов и содержать только латинские буквы, цифры и специальные символы.");
       return;  // Прерываем выполнение функции, если логин некорректен
   }

   // Валидация пароля
   const passwordPattern = /^[A-Za-z\d@$!%*?&]{10,30}$/;
   if (!passwordPattern.test(password.value)) {
       alert("Пароль должен содержать от 10 до 30 символов, включая латинские буквы, цифры и спецсимволы.");
       return;  // Прерываем выполнение функции, если пароль некорректен
   }

   let admin = {
        "firstName": login.value,
        "login": login.value,
        "password": password.value
   };

   const requestOptions = {
       method: 'POST',
       headers: {'Content-Type': 'application/json;charset=utf-8'},
       body: JSON.stringify(admin)
   };

   fetch(endpoint, requestOptions)
    .then(response => response.json())
    .then(data => {
      if (data.code != 200) {
        alert("Ошибка при добавлении админа!");
      } else {
        alert("Админ успешно добавлен!");
        document.getElementById("addAdminForm").reset();
      }
    })
    .catch(error => {
            console.error('There was a problem with the fetch operation:', error);
    });
}
