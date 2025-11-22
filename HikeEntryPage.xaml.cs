using System;
using Microsoft.Maui.Controls;
using MHikeApp.Models;

namespace MHikeApp
{
    public partial class HikeEntryPage : ContentPage
    {
        public HikeEntryPage()
        {
            InitializeComponent();
        }

        async void OnSaveButtonClicked(object sender, EventArgs e)
        {
            var hike = (Hike)BindingContext;
            if (string.IsNullOrWhiteSpace(hike.Name) || string.IsNullOrWhiteSpace(hike.Location))
            {
                await DisplayAlert("Error", "Please fill in all required fields.", "OK");
                return;
            }

            await App.Database.SaveHikeAsync(hike);
            await Navigation.PopAsync();
        }

        async void OnDeleteButtonClicked(object sender, EventArgs e)
        {
            var hike = (Hike)BindingContext;
            await App.Database.DeleteHikeAsync(hike);
            await Navigation.PopAsync();
        }
    }
}
