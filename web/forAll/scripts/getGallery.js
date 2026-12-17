const imageFolder = '../forAll/img/';
const images = ['img_main/world1.jpg', 'img_main/world2.jpg',
    ...["Brass Tide","Nova Dash","Orbit Iris","Verdant Oath","Ember Veil","Atlas Nocturne"].flatMap(name =>
        [1, 2].map(side => `img_for_figures/${name.replaceAll(' ', '_')}/${side}.jpg`))
];

const carousel = document.getElementById('carousel');

function loadImages() {
    images.forEach((image, index) => {
        const itemDiv = document.createElement('div');
        itemDiv.classList.add('item');
        if (index === 0) {
            itemDiv.classList.add('active'); // Делаем первое изображение активным

        }
        const imgElement = document.createElement('img');
        imgElement.src = imageFolder + image;
        imgElement.alt = `Image ${index + 1}`;

        itemDiv.appendChild(imgElement);
        carousel.appendChild(itemDiv);
    });

}
loadImages();
