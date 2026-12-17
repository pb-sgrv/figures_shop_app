let endpoint = '/users/getUserName';


fetch(endpoint)
.then(response => response.json())
.then(data => {
  let f_name = document.getElementById('f_name');
  let l_name = document.getElementById('l_name');
  let ptr = document.getElementById('ptr');
  let login = document.getElementById('login');
  let dob = document.getElementById('dob');
  let city = document.getElementById('city');

  f_name.innerHTML = "Имя: " + data["firstName"];
  l_name.innerHTML = "Фамилия: " + data["lastName"];
  ptr.innerHTML = "Отчество: " + data["patronym"];
  login.innerHTML = "Логин: " + data["login"];
  dob.innerHTML = "Дата рожения: " + data["dateOfBirth"];
  city.innerHTML = "Город проживания: " + data["cityName"];


})
.catch(error => {
        console.error('There was a problem with the fetch operation:', error);
});
