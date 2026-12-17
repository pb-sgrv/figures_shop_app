let endpoint_getUserName = '/users/getUserName';


fetch(endpoint_getUserName)
.then(response => response.json())
.then(data => {
  let reply = document.getElementById('account_name');
  reply.innerHTML = data["firstName"];

})
.catch(error => {
        console.error('There was a problem with the fetch operation:', error);
});
