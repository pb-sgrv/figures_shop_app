const endpoint1 = '/cities/getCities';


fetch(endpoint1)
  .then(response => response.json())
  .then(data1 => {

    let select = document.getElementById('cities');

    for (let key in data1) {
      var opt = document.createElement('option');
      opt.value = data1[key];
      opt.innerHTML = data1[key];

      select.appendChild(opt)
    }

  })
  .catch(error => {
      console.error('There was a problem with the fetch operation:', error);
  });
